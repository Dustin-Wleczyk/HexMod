#!/usr/bin/env python3
"""Build the NeoForge ports from sibling source checkouts and checksum-locked inputs."""
import argparse
from concurrent.futures import FIRST_COMPLETED, ThreadPoolExecutor, wait
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
from urllib.parse import quote

BUILD_TASKS = {
    "DynamicKeybinds-Library": ":neoforge:jar",
    "wnboi": ":neoforge:jar",
    "MieLib": ":neoforge:jar",
    "miehex-1.21.1-fabric-neoforge": ":miehex:jar",
}
PRODUCERS = {
    "at/petrak/hexcasting/hexcasting/": ("HexMod", "hexcasting-"),
    "dev/munebase/dynamickeybinds/dynamickeybinds-neoforge/": ("DynamicKeybinds-Library", "dynamickeybinds-neoforge-"),
    "com/samsthenerd/wnboi/wnboi-neoforge/": ("wnboi", "wnboi-neoforge-"),
    "cn/xm1221/MieLib/mielib-neoforge/": ("MieLib", "mielib-neoforge-"),
    "org/hexcasting/addons/fixture/hexal/": ("Hexal", "hexal-"),
    "org/hexcasting/addons/integration/hexal-nexus/": ("Hexal", "hexal-"),
    "org/hexcasting/addons/fixture/hexcellular/": ("hexcellular", "hexcellular-"),
    "org/hexcasting/addons/fixture/hexkinetics/": ("HexKinetics", "hexkinetics-"),
    "org/hexcasting/addons/fixture/hexmachina/": ("HexMachina", "hexmachina-"),
    "org/hexcasting/addons/fixture/hexpose/": ("hexpose", "hexpose-"),
    "org/hexcasting/addons/fixture/moreiotas/": ("MoreIotas", "moreiotas-"),
    "org/hexcasting/addons/fixture/oneironaut/": ("oneironaut", "oneironaut-"),
}
REPOSITORIES = {
    "com/klikli_dev/": "https://dl.cloudsmith.io/public/klikli-dev/mods/maven/",
    "org/clojure/": "https://repo.maven.apache.org/maven2/",
    "io/github/classgraph/": "https://repo.maven.apache.org/maven2/",
    "dev/architectury/": "https://maven.architectury.dev/",
    "curse/maven/": "https://www.cursemaven.com/",
}
GECKOLIB = ("https://cdn.modrinth.com/data/8BmcQJ2H/versions/2s1O42FX/geckolib-neoforge-26.3-5.5.7.jar",
            "0ec0677c0e2f24fd5925aabe999dd2af2393662a26b16b00f688cf38838b08e3")
RUNTIME = {
    "architectury-neoforge-22.0.5.jar": ("https://maven.architectury.dev/dev/architectury/architectury-neoforge/22.0.5/architectury-neoforge-22.0.5.jar",
                                        "345aedb76d86a3a068ceffae4d90bb59d7566150b45b61692fe2c070405365a7"),
    "cloth-config-348521-8952995.jar": ("https://www.cursemaven.com/curse/maven/cloth-config-348521/8952995/cloth-config-348521-8952995.jar",
                                       "24adcf323c6a439226aced11d2cd4f8e6e629b82de6f1c7d71a7b9ba37ebf81d"),
    "geckolib-5.5.7.jar": GECKOLIB,
    "kotlinforforge-6.4.0-all.jar": ("https://cdn.modrinth.com/data/ordsPcFz/versions/9fo5CJQk/kotlinforforge-6.4.0-all.jar",
                                    "32a1eb34dbdcfe5852dccc7b0320083f07c1a51ab14a2934fa43429df967a5b7"),
    "modonomicon-26.3-neoforge-2.23.1.jar": (
        REPOSITORIES["com/klikli_dev/"] + "com/klikli_dev/modonomicon-26.3-neoforge/2.23.1/modonomicon-26.3-neoforge-2.23.1.jar",
        "778e4434554cc31a06eafe782901044231a24e9e3370155a196382262ef94316"),
}


def digest(path):
    result = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(128 * 1024), b""):
            result.update(chunk)
    return result.hexdigest()


def verify(path, expected):
    if digest(path) != expected:
        raise ValueError(f"Checksum differs for {path}. Expected {expected}")


def producer(path):
    return next((info for prefix, info in PRODUCERS.items() if path.startswith(prefix)), None)


def read_locks(source):
    return [item for path in (source / "dependency-lock.json", source / "provider-lock.json")
            if path.is_file() for item in json.loads(path.read_text())]


def maven_descriptor(path):
    parts = Path(path).parts
    group, artifact, version = ".".join(parts[:-3]), parts[-3], parts[-2]
    return (f"<project><modelVersion>4.0.0</modelVersion><groupId>{group}</groupId>"
            f"<artifactId>{artifact}</artifactId><version>{version}</version></project>\n")


def download(url, destination, expected):
    if not url.startswith("https://"):
        raise ValueError(f"Use an HTTPS source for {destination}")
    target = destination.with_suffix(destination.suffix + ".part")
    subprocess.run(["curl", "-q", "--fail", "--silent", "--show-error", "--location", "--retry", "2",
                    "--max-time", "120", "--output", str(target), url], check=True)
    verify(target, expected)
    target.replace(destination)


def prepare_external(item, destination):
    path = item["path"]
    if path.endswith(".pom") and path.startswith(("dev/architectury/", "curse/maven/")):
        destination.write_bytes(maven_descriptor(path).encode("utf-8"))
        return
    url = item.get("publisher_download")
    if path == "maven/modrinth/geckolib/5.5.7/geckolib-5.5.7.jar":
        url = GECKOLIB[0]
    if not url:
        url = next((base + quote(path, safe="/") for prefix, base in REPOSITORIES.items()
                    if path.startswith(prefix)), None)
    if not url:
        raise ValueError(f"No public source for locked input {path}")
    download(url, destination, item["sha256"])


def stage(locks, maven, built):
    for item in locks:
        path = item["path"]
        destination = (maven / path).resolve()
        if maven not in destination.parents:
            raise ValueError(f"Input path escapes the Maven directory: {path}")
        if not destination.exists():
            destination.parent.mkdir(parents=True, exist_ok=True)
            origin = producer(path)
            if not origin:
                prepare_external(item, destination)
            elif path.endswith(".pom"):
                destination.write_bytes(maven_descriptor(path).encode("utf-8"))
            else:
                shutil.copyfile(built[origin[0]], destination)
        verify(destination, item["sha256"])


def build(owner, source, maven, output):
    launcher = [str(source / "gradlew")]
    if os.name == "nt":
        launcher = ["cmd", "/c", str(source / "gradlew.bat")]
    command = [*launcher, BUILD_TASKS.get(owner, ":jar"), "--console=plain", "--no-build-cache", "--max-workers=2"]
    if owner not in ("DynamicKeybinds-Library", "wnboi"):
        command += ["-PhexLocalMaven=" + str(maven)]
    with (output / (owner + ".log")).open("w", encoding="utf-8") as log:
        log.write(" ".join(command) + "\n")
        log.flush()
        subprocess.run(command, cwd=source, stdout=log, stderr=subprocess.STDOUT, check=True)
    expected_prefix = {entry[0]: entry[1] for entry in PRODUCERS.values()}.get(owner)
    if not expected_prefix:
        expected_prefix = {"SlateWork": "slate_work-", "hex-keys-addon": "hexkeys-",
                           "miehex-1.21.1-fabric-neoforge": "miehex-"}.get(owner, owner.lower() + "-")
    jars = [path for path in source.rglob("*.jar")
            if path.parent.name == "libs" and path.parent.parent.name in ("build", "build.nosync")
            and path.name.lower().startswith(expected_prefix)
            and not path.stem.endswith(("-dev", "-sources", "-javadoc", "-acceptance", "-test"))]
    if len(jars) != 1:
        raise ValueError(f"Expected one game JAR for {owner}, got {jars}")
    print(owner, digest(jars[0]), flush=True)
    return jars[0]


def schedule(sources, maven, output, workers):
    locks = {owner: read_locks(port) for owner, port in sources.items()}
    stage([item for inputs in locks.values() for item in inputs if not producer(item["path"])], maven, {})
    dependencies = {owner: {info[0] for item in inputs if (info := producer(item["path"]))}
                    for owner, inputs in locks.items()}
    weights = {owner: sum(owner in owners for owners in dependencies.values()) for owner in sources}
    built = {}
    pending = set(sources)
    jobs = {}
    with ThreadPoolExecutor(workers) as pool:
        while pending or jobs:
            ready = sorted((owner for owner in pending if dependencies[owner] <= built.keys()),
                           key=lambda owner: (-weights[owner], owner))
            for owner in ready[:workers - len(jobs)]:
                stage(locks[owner], maven, built)
                jobs[pool.submit(build, owner, sources[owner], maven, output)] = owner
                pending.remove(owner)
            if not jobs:
                raise ValueError(f"Missing or cyclic producers: {sorted(pending)}")
            finished, _ = wait(jobs, return_when=FIRST_COMPLETED)
            for job in finished:
                built[jobs.pop(job)] = job.result()
    return built


def stage_release(artifacts, output, runtime):
    mods = output / "mods"
    mods.mkdir(exist_ok=True)
    for artifact in artifacts.values():
        shutil.copyfile(artifact, mods / artifact.name)
    if runtime:
        for filename, (url, sha256) in RUNTIME.items():
            download(url, mods / filename, sha256)
    (output / "mods.sha256").write_text(
        "".join(f"{digest(jar)}  {jar.name}\n" for jar in sorted(mods.glob("*.jar"))), encoding="utf-8")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--sources", type=Path, required=True, help="Directory of port repositories, one per fork")
    parser.add_argument("--maven", type=Path, required=True, help="Local checksum-locked Maven input directory")
    parser.add_argument("--output", type=Path, required=True, help="Build logs, staged JARs and checksum manifest")
    parser.add_argument("--workers", type=int, default=2)
    parser.add_argument("--runtime", action="store_true", help="Include the five publisher runtime dependencies")
    args = parser.parse_args()
    sources = {path.name: path / "port" for path in args.sources.resolve().iterdir()
               if (path / "port/gradlew").is_file()}
    if not sources:
        parser.error("No port checkouts found under --sources")
    output = args.output.resolve()
    output.mkdir(parents=True, exist_ok=True)
    maven = args.maven.resolve()
    maven.mkdir(parents=True, exist_ok=True)
    artifacts = schedule(sources, maven, output, args.workers)
    stage_release(artifacts, output, args.runtime)


if __name__ == "__main__":
    main()
