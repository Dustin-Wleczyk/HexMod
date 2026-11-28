package at.petrak.hexcasting.client.guidebook;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.casting.math.HexDir;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.api.casting.math.HexSignature;
import at.petrak.hexcasting.common.lib.hex.HexActions;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.regex.Pattern;

/** Reads the preserved HexMod entry data for the native guidebook viewer. */
final class HexGuidebookPages {
    private static final String BOOK_ROOT = "patchouli_books/thehexbook/";
    private static final Pattern INTERNAL_LINK = Pattern.compile("\\$\\(l:([^)]*)\\)(.*?)/\\$", Pattern.DOTALL);
    private record BookResource(Identifier id, Resource resource, String path) {}
    record PageVisual(List<Identifier> images, boolean imageBorder, String imageTitle,
                      List<Identifier> recipes, List<Identifier> secondRecipes, boolean cycleRecipes,
                      List<HexPattern> patterns, String patternTitle, boolean manualPattern, boolean patternStrokeOrder,
                      String recipeTitle, String spotlightItems, String spotlightTitle,
                      boolean linkRecipe, boolean linkRecipe2, String linkUrl, String linkLabel, boolean filler) {
        static final PageVisual NONE = new PageVisual(List.of(), false, "", List.of(), List.of(), false, List.of(), "", false, true, "", "", "", false, false, "", "", false);
        boolean hasImage() { return !images.isEmpty(); }
        boolean hasRecipes() { return !recipes.isEmpty() || !secondRecipes.isEmpty(); }
        boolean hasPatterns() { return !patterns.isEmpty(); }
        boolean hasSpotlight() { return !spotlightItems.isBlank(); }
    }
    record SearchEntry(Component title, int page, List<String> terms) {
        boolean matches(String query) {
            var folded = query.toLowerCase(Locale.ROOT);
            var normalizedQuery = normalizeSearchTerm(folded);
            if (normalizedQuery.isBlank()) return false;
            var queryWords = normalizedQuery.split(" ");
            return title.getString().toLowerCase(Locale.ROOT).contains(folded)
                || terms.stream().map(term -> term.toLowerCase(Locale.ROOT)).anyMatch(term ->
                    term.contains(folded) || normalizeSearchTerm(term).contains(normalizedQuery)
                        || java.util.Arrays.stream(queryWords).filter(word -> !word.isBlank()).allMatch(normalizeSearchTerm(term)::contains));
        }
    }
    record BookContent(List<Component> pages, List<PageVisual> visuals, List<SearchEntry> searchEntries,
                       Map<Integer, Component> headings, java.util.Set<Integer> sectionStarts, Map<String, Integer> locations, java.util.Set<String> unlockedEntries, Map<String,String> entryIcons) {}

    private HexGuidebookPages() {}

    static BookContent load(ResourceManager resources, ClientAdvancements advancements) {
        var textMacros = loadTextMacros(resources);
        var pages = new ArrayList<Component>();
        var visuals = new ArrayList<PageVisual>();
        var headings = new HashMap<Integer, Component>();
        var sectionStarts = new java.util.HashSet<Integer>();
        var locale = Minecraft.getInstance().options.languageCode;
        var root = BOOK_ROOT + locale + "/";
        var fallbackRoot = BOOK_ROOT + "en_us/";
        var categories = new ArrayList<>(listWithFallback(resources, root + "categories", fallbackRoot + "categories"));
        var entries = new ArrayList<>(listWithFallback(resources, root + "entries", fallbackRoot + "entries"));
        categories.removeIf(resource -> !flagEnabled(read(resource.resource())));
        categories.sort(Comparator.comparingInt(HexGuidebookPages::sortNum).thenComparing(BookResource::path));
        entries.sort(Comparator.comparingInt(HexGuidebookPages::sortNum).thenComparing(BookResource::path));

        var categoryEntries = new HashMap<String, List<BookResource>>();
        int navigationPageCount = 2;
        for (var category : categories) {
            var categoryPath = stripJsonSuffix(category.path());
            var categoryId = HexAPI.modLoc(categoryPath);
            var matching = new ArrayList<BookResource>();
            for (var resource : entries) {
                var entry = read(resource.resource());
                if (!flagEnabled(entry) || !belongsToCategory(entry, categoryId)) continue;
                boolean unlocked = !entry.has("advancement") || hasAdvancement(advancements, entry.get("advancement").getAsString());
                if (!unlocked && entry.has("secret") && entry.get("secret").getAsBoolean()) continue;
                matching.add(resource);
            }
            categoryEntries.put(categoryPath, matching);
            navigationPageCount += Math.max(1, (matching.size() + 10) / 11);
        }

        var categoryIndexPages = new HashMap<String, Integer>();
        int nextNavigationPage = 3;
        for (var category : categories) {
            var categoryPath = stripJsonSuffix(category.path());
            categoryIndexPages.put(categoryPath, nextNavigationPage);
            nextNavigationPage += Math.max(1, (categoryEntries.getOrDefault(categoryPath, List.of()).size() + 10) / 11);
        }

        // Book click events use one-based page numbers. Resolve all targets before
        // translating text so cross-links can point at their actual entry pages.
        var targets = new HashMap<String, Integer>();
        var unlockedEntries = new java.util.HashSet<String>();
        var entryIcons = new HashMap<String,String>();
        var pageTitles = new HashMap<Integer, Component>();
        var searchEntries = new ArrayList<SearchEntry>();
        int pageNumber = navigationPageCount + 1;
        for (var category : categories) {
            var categoryJson = read(category.resource());
            if (categoryJson == null) continue;
            var categoryName = stripJsonSuffix(category.path());
            var categoryId = HexAPI.modLoc(categoryName);
            int categoryPage = categoryIndexPages.get(categoryName);
            targets.put(categoryName, categoryPage);
            targets.put("category/" + categoryName, categoryPage);
            pageTitles.put(categoryPage, Component.translatable(string(categoryJson, "name", "item.hexcasting.guidebook")));
            sectionStarts.add(categoryPage - 1);
            for (var entryResource : entries) {
                var entry = read(entryResource.resource());
                if (!flagEnabled(entry) || !belongsToCategory(entry, categoryId)) continue;
                boolean unlocked = !entry.has("advancement") || hasAdvancement(advancements, entry.get("advancement").getAsString());
                if (!unlocked && entry.has("secret") && entry.get("secret").getAsBoolean()) continue;
                var entryPath = stripJsonSuffix(entryResource.path());
                if(unlocked) unlockedEntries.add("entry/"+entryPath);
                entryIcons.put("entry/"+entryPath,string(entry,"icon","minecraft:book"));
                targets.put(entryPath, pageNumber);
                targets.put("entry/" + entryPath, pageNumber);
                targets.put("category/" + categoryName + "/" + entryPath, pageNumber);
                var entryTitle = Component.translatable(string(entry, "name", "hexcasting.guidebook.entry"));
                pageTitles.put(pageNumber, entryTitle);
                headings.put(pageNumber - 1, entryTitle);
                sectionStarts.add(pageNumber - 1);
                searchEntries.add(new SearchEntry(entryTitle, pageNumber, searchTerms(entry)));
                if (unlocked && entry.has("pages") && entry.get("pages").isJsonArray()) {
                    var entryPages = entry.getAsJsonArray("pages");
                    int validPageOffset = 0;
                    for (int i = 0; i < entryPages.size(); i++) {
                        var entryPage = entryPages.get(i);
                        if (!entryPage.isJsonObject() && !(entryPage.isJsonPrimitive() && entryPage.getAsJsonPrimitive().isString())) continue;
                        int anchoredPage = pageNumber + validPageOffset++;
                        if (!entryPage.isJsonObject() || !entryPage.getAsJsonObject().has("anchor")) continue;
                        var anchor = entryPage.getAsJsonObject().get("anchor").getAsString();
                        targets.put(entryPath + "#" + anchor, anchoredPage);
                        targets.put("anchor:" + anchor, anchoredPage);
                        pageTitles.put(anchoredPage, entryTitle);
                        var tail = anchor.substring(Math.max(anchor.lastIndexOf('/'), anchor.lastIndexOf(':')) + 1);
                        addUniqueAnchorTarget(targets, "anchor-tail:" + tail, anchoredPage);
                    }
                }
                pageNumber += unlocked ? Math.max(1, pageCount(entry)) : 1;
            }
        }

        // Native book navigation pages replace Patchouli's category and entry sidebar.
        // Each entry link points to the same computed page target used by body links.
        headings.put(0, Component.translatable("item.hexcasting.book"));
        addPage(pages, visuals, translated("hexcasting.landing", targets, pageTitles, textMacros), PageVisual.NONE);
        headings.put(1, Component.translatable("hexcasting.guidebook.contents"));
        var contents = Component.empty();
        for (var category : categories) {
            var categoryPath = stripJsonSuffix(category.path());
            var categoryJson = read(category.resource());
            var categoryLink = Component.translatable(string(categoryJson, "name", "item.hexcasting.guidebook"))
                .withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.UNDERLINE)
                .withStyle(style -> style.withClickEvent(new ClickEvent.ChangePage(categoryIndexPages.get(categoryPath)))
                    .withHoverEvent(new HoverEvent.ShowText(Component.translatable("hexcasting.guidebook.open_category"))));
            contents = contents.append(categoryLink).append(Component.literal("\n"));
        }
        addPage(pages, visuals, contents, PageVisual.NONE);
        for (var category : categories) {
            var categoryPath = stripJsonSuffix(category.path());
            var categoryJson = read(category.resource());
            var categoryName = Component.translatable(string(categoryJson, "name", "item.hexcasting.guidebook"));
            var matching = categoryEntries.getOrDefault(categoryPath, List.of());
            int chunks = Math.max(1, (matching.size() + 10) / 11);
            for (int chunk = 0; chunk < chunks; chunk++) {
                headings.put(pages.size(), categoryName);
                var indexPage = Component.empty();
                if (chunk == 0 && categoryJson.has("description")) {
                    indexPage.append(translated(categoryJson.get("description").getAsString(), targets, pageTitles, textMacros));
                    indexPage.append(Component.literal("\n\n"));
                }
                int start = chunk * 11;
                int end = Math.min(matching.size(), start + 11);
                for (int i = start; i < end; i++) {
                    var resource = matching.get(i);
                    var entry = read(resource.resource());
                    var entryPath = stripJsonSuffix(resource.path());
                    int destination = targets.getOrDefault(entryPath, 1);
                    var entryLink = Component.translatable(string(entry, "name", "hexcasting.guidebook.entry"))
                        .withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.UNDERLINE)
                        .withStyle(style -> style.withClickEvent(new ClickEvent.ChangePage(destination))
                            .withHoverEvent(new HoverEvent.ShowText(Component.translatable("hexcasting.guidebook.open_entry"))));
                    indexPage = indexPage.append(Component.literal("• ")).append(entryLink).append(Component.literal("\n"));
                }
                if (chunks > 1) indexPage = indexPage.append(Component.literal((chunk + 1) + "/" + chunks));
                addPage(pages, visuals, indexPage, PageVisual.NONE);
            }
        }

        for (var category : categories) {
            var categoryJson = read(category.resource());
            if (categoryJson == null) continue;
            var categoryPath = category.path();
            var categoryId = HexAPI.modLoc(stripJsonSuffix(categoryPath));
            for (var entryResource : entries) {
                var entry = read(entryResource.resource());
                if (!flagEnabled(entry) || !belongsToCategory(entry, categoryId)) continue;
                boolean unlocked = !entry.has("advancement") || hasAdvancement(advancements, entry.get("advancement").getAsString());
                if (!unlocked && entry.has("secret") && entry.get("secret").getAsBoolean()) continue;
                appendEntry(pages, visuals, entry, unlocked, targets, pageTitles, textMacros);
            }
        }

        if (pages.isEmpty()) {
            addPage(pages, visuals, Component.translatable("item.hexcasting.guidebook"), PageVisual.NONE);
            addPage(pages, visuals, Component.translatable("hexcasting.guidebook.unavailable"), PageVisual.NONE);
        }
        var locations = new HashMap<String, Integer>();
        locations.put("landing", 0); locations.put("contents", 1);
        targets.forEach((key, value) -> { if (key.startsWith("entry/") || key.startsWith("category/")) locations.put(key, value - 1); });
        return new BookContent(List.copyOf(pages), List.copyOf(visuals), List.copyOf(searchEntries), Map.copyOf(headings), java.util.Set.copyOf(sectionStarts), Map.copyOf(locations), java.util.Set.copyOf(unlockedEntries), Map.copyOf(entryIcons));
    }

    private static void appendEntry(List<Component> pages, List<PageVisual> visuals, JsonObject entry, boolean unlocked,
                                    Map<String, Integer> targets, Map<Integer, Component> pageTitles,
                                    Map<String, String> textMacros) {
        if (!unlocked) {
            addPage(pages, visuals, Component.translatable("hexcasting.guidebook.locked"), PageVisual.NONE);
            return;
        }
        if (!entry.has("pages") || !entry.get("pages").isJsonArray() || pageCount(entry) == 0) {
            addPage(pages, visuals, Component.empty(), PageVisual.NONE);
            return;
        }
        for (var pageElement : entry.getAsJsonArray("pages")) {
            if (pageElement.isJsonPrimitive() && pageElement.getAsJsonPrimitive().isString()) {
                addPage(pages, visuals, translated(pageElement.getAsString(), targets, pageTitles, textMacros), PageVisual.NONE);
                continue;
            }
            if (!pageElement.isJsonObject()) continue;
            var page = pageElement.getAsJsonObject();
            var type = string(page, "type", "patchouli:text");
            var content = Component.empty();
            var imagePaths = new ArrayList<Identifier>();
            var firstRecipeIds = new ArrayList<Identifier>();
            var secondRecipeIds = new ArrayList<Identifier>();
            var pagePatterns = new ArrayList<HexPattern>();
            var patternTitle = "";
            boolean manualPattern = false;
            boolean patternStrokeOrder = true;
            var recipeTitle = "";
            var imageTitle = string(page, "title", "");
            var spotlightItems = "";
            var spotlightTitle = string(page, "title", "");
            var linkUrl = "";
            var linkLabel = "";
            boolean filler = type.endsWith(":empty") && (!page.has("draw_filler") || page.get("draw_filler").getAsBoolean());
            boolean linkRecipe = false;
            boolean linkRecipe2 = true;
            boolean imageBorder = page.has("border") && page.get("border").getAsBoolean();
            boolean cycleRecipes = false;
            if (type.endsWith(":pattern") && page.has("op_id")) {
                var patternId = Identifier.tryParse(page.get("op_id").getAsString());
                if (patternId != null && HexActions.REGISTRY.getValue(patternId) != null) {
                    pagePatterns.add(HexActions.REGISTRY.getValue(patternId).prototype());
                    patternTitle = string(page, "header", "");
                    if (patternTitle.isBlank()) {
                        var bookKey = "hexcasting.action.book." + patternId;
                        var actionKey = "hexcasting.action." + (!I18n.get(bookKey).equals(bookKey) ? "book." : "") + patternId;
                        patternTitle = actionKey;
                    }
                }
                var input = string(page, "input", "");
                var output = string(page, "output", "");
                if (!input.isEmpty() || !output.isEmpty()) {
                    content = content.append(signatureLine(input, output)).append(Component.literal("\n"));
                }
            } else if (type.endsWith(":crafting") || type.endsWith(":smelting") || type.endsWith(":stonecutting")
                || type.endsWith(":brainsweep")) {
                if (page.has("recipe")) firstRecipeIds.add(id(page.get("recipe").getAsString()));
                if (page.has("recipe2")) secondRecipeIds.add(id(page.get("recipe2").getAsString()));
                recipeTitle = string(page, "title", "");
                linkRecipe = !page.has("link_recipe") || page.get("link_recipe").getAsBoolean();
                linkRecipe2 = !page.has("link_recipe2") || page.get("link_recipe2").getAsBoolean();
            } else if (type.endsWith(":crafting_multi")) {
                linkRecipe = !page.has("link_recipe") || page.get("link_recipe").getAsBoolean();
                recipeTitle = string(page, "heading", "");
                if (page.has("recipes") && page.get("recipes").isJsonArray()) {
                    for (var recipe : page.getAsJsonArray("recipes")) {
                        firstRecipeIds.add(id(recipe.getAsString()));
                    }
                    cycleRecipes = firstRecipeIds.size() > 1;
                }
            } else if (type.endsWith(":image")) {
                if (page.has("images") && page.get("images").isJsonArray()) {
                    for (var image : page.getAsJsonArray("images")) {
                        imagePaths.add(id(image.getAsString()));
                    }
                } else if (page.has("image")) {
                    imagePaths.add(id(page.get("image").getAsString()));
                }
            } else if (type.endsWith(":entity") && page.has("entity")) {
                content = content.append(Component.literal(page.get("entity").getAsString())).append(Component.literal("\n"));
            } else if (type.endsWith(":spotlight")) {
                if (page.has("item")) spotlightItems = page.get("item").getAsString();
                linkRecipe = page.has("link_recipe") && page.get("link_recipe").getAsBoolean();
            } else if (type.endsWith(":manual_pattern") || type.endsWith(":manual_pattern_nosig")) {
                manualPattern = true;
                patternStrokeOrder = !page.has("stroke_order") || page.get("stroke_order").getAsBoolean();
                if (page.has("header")) {
                    patternTitle = page.get("header").getAsString();
                } else if (page.has("op_id")) {
                    var actionId = Identifier.tryParse(page.get("op_id").getAsString());
                    if (actionId != null) {
                        var bookKey = "hexcasting.action.book." + actionId;
                        patternTitle = !I18n.get(bookKey).equals(bookKey)
                            ? bookKey : "hexcasting.action." + actionId;
                    }
                }
                var patterns = page.get("patterns");
                if (patterns != null) {
                    if (patterns.isJsonArray()) {
                        for (var pattern : patterns.getAsJsonArray()) {
                            var manualPatternJson = pattern.getAsJsonObject();
                            pagePatterns.add(parseManualPattern(manualPatternJson));
                        }
                    } else if (patterns.isJsonObject()) {
                        var manualPatternJson = patterns.getAsJsonObject();
                        pagePatterns.add(parseManualPattern(manualPatternJson));
                    }
                }
                if (type.endsWith(":manual_pattern") && (page.has("input") || page.has("output"))) {
                    content = content.append(signatureLine(string(page, "input", ""), string(page, "output", "")))
                        .append(Component.literal("\n"));
                }
            } else if (type.endsWith(":link")) {
                if (page.has("link_text") && page.has("url")) {
                    linkUrl = page.get("url").getAsString();
                    linkLabel = page.get("link_text").getAsString();
                }
            }

            if (page.has("text") && page.get("text").isJsonPrimitive()) {
                content = content.append(translated(page.get("text").getAsString(), targets, pageTitles, textMacros));
            } else if (page.has("title") && !type.endsWith(":image") && !type.endsWith(":spotlight")
                && firstRecipeIds.isEmpty() && secondRecipeIds.isEmpty()) {
                content = content.append(translated(page.get("title").getAsString(), targets, pageTitles, textMacros));
            }
            if (content.getString().isBlank()) {
                if (page.has("recipe") && firstRecipeIds.isEmpty()) content = Component.translatable("hexcasting.guidebook.recipe", page.get("recipe").getAsString());
                else if (page.has("item")) content = Component.literal(page.get("item").getAsString());
            }
            addPage(pages, visuals, content, new PageVisual(List.copyOf(imagePaths), imageBorder, imageTitle,
                List.copyOf(firstRecipeIds), List.copyOf(secondRecipeIds), cycleRecipes, List.copyOf(pagePatterns), patternTitle,
                manualPattern, patternStrokeOrder,
                recipeTitle, spotlightItems, spotlightTitle, linkRecipe, linkRecipe2, linkUrl, linkLabel, filler));
        }
    }

    private static void addPage(List<Component> pages, List<PageVisual> visuals, Component component, PageVisual visual) {
        pages.add(component);
        visuals.add(visual);
    }

    private static Identifier id(String value) {
        var parsed = Identifier.tryParse(value);
        return parsed == null ? HexAPI.modLoc(value) : parsed;
    }

    private static MutableComponent signatureLine(String input, String output) {
        return Component.literal(input).withStyle(ChatFormatting.UNDERLINE)
            .append(Component.literal(" → "))
            .append(Component.literal(output).withStyle(ChatFormatting.UNDERLINE));
    }

    private static HexPattern parseManualPattern(JsonObject pattern) {
        var direction = string(pattern, "startdir", "EAST");
        var signature = string(pattern, "signature", "");
        return new HexPattern(HexDir.valueOf(direction), HexSignature.fromAnglesStringUnchecked(signature));
    }

    private static boolean hasAdvancement(ClientAdvancements advancements, String id) {
        var identifier = Identifier.tryParse(id);
        if (identifier == null) return false;
        var holder = advancements.get(identifier);
        if (holder == null) return false;
        var progress = advancements.progress().get(holder);
        return progress != null && progress.isDone();
    }

    private static Component translated(String key, Map<String, Integer> targets, Map<Integer, Component> pageTitles,
                                       Map<String, String> textMacros) {
        var text = I18n.get(key);
        if (text.equals(key)) return Component.translatable(key);
        text = expandMacros(text, textMacros);
        text = text.replace("$(br2)", "\n\n").replace("$(2br)", "\n\n").replace("$(br)", "\n")
            .replace("$(p)", "\n\n").replace("$(li)", "\n• ");
        var result = Component.empty();
        var matcher = INTERNAL_LINK.matcher(text);
        int offset = 0;
        while (matcher.find()) {
            result.append(formatted(text.substring(offset, matcher.start())));
            var target = matcher.group(1);
            var link = formatted(matcher.group(2)).withStyle(ChatFormatting.AQUA, ChatFormatting.UNDERLINE);
            var destination = resolveTarget(target, targets);
            if (destination != null) {
                link = link.withStyle(style -> style.withClickEvent(new ClickEvent.ChangePage(destination))
                    .withHoverEvent(new HoverEvent.ShowText(pageTitles.getOrDefault(destination,
                        Component.translatable("hexcasting.guidebook.open_entry")))));
            } else if (target.startsWith("https://") || target.startsWith("http://")) {
                try {
                    link = link.withStyle(style -> style.withClickEvent(new ClickEvent.OpenUrl(java.net.URI.create(target)))
                        .withHoverEvent(new HoverEvent.ShowText(Component.literal(target))));
                } catch (IllegalArgumentException ignored) {
                    // Keep malformed links readable without attaching a click action.
                }
            }
            result.append(link);
            offset = matcher.end();
        }
        result.append(formatted(text.substring(offset)));
        return result;
    }

    private static MutableComponent formatted(String text) {
        var result = Component.empty();
        var style = net.minecraft.network.chat.Style.EMPTY;
        var macros = Pattern.compile("\\$\\(([^)]*)\\)|/\\$").matcher(text);
        int offset = 0;
        while (macros.find()) {
            if (macros.start() > offset) result.append(Component.literal(text.substring(offset, macros.start())).withStyle(style));
            if (macros.group(1) == null) {
                style = net.minecraft.network.chat.Style.EMPTY;
                offset = macros.end();
                continue;
            }
            var macro = macros.group(1);
            if (macro.isEmpty() || macro.equals("reset") || macro.equals("clear")) {
                style = net.minecraft.network.chat.Style.EMPTY;
            } else if (macro.equals("nocolor")) {
                style = style.withColor((net.minecraft.network.chat.TextColor)null);
            } else if (macro.equals("action")) {
                style = style.withColor(0xFC77BE).applyFormat(ChatFormatting.BOLD);
            } else if (macro.equals("item")) {
                style = style.withColor(ChatFormatting.DARK_AQUA);
            } else if (macro.equals("thing")) {
                style = style.withColor(0x8D6ACC);
            } else if (macro.equals("media")) {
                style = style.withColor(0x74B3F2);
            } else if (macro.equals("hex")) {
                style = style.withColor(0xB38EF3);
            } else if (macro.startsWith("#") && (macro.length() == 4 || macro.length() == 7)) {
                try {
                    var rgb = macro.substring(1);
                    if (rgb.length() == 3) rgb = "" + rgb.charAt(0) + rgb.charAt(0) + rgb.charAt(1) + rgb.charAt(1) + rgb.charAt(2) + rgb.charAt(2);
                    style = style.withColor(Integer.parseInt(rgb, 16));
                } catch (NumberFormatException ignored) {
                    // Leave invalid color macros visually inert.
                }
            } else if (macro.startsWith("k:") || macro.startsWith("key:") || macro.startsWith("keybind:")) {
                var binding = macro.substring(macro.indexOf(':') + 1);
                net.minecraft.client.KeyMapping mapping = null;
                for (var keyMapping : Minecraft.getInstance().options.keyMappings) {
                    if (keyMapping.getName().equals(binding) || keyMapping.getName().equals("key." + binding)) {
                        mapping = keyMapping;
                        break;
                    }
                }
                result.append(keybindText(binding, mapping == null ? null : mapping.getTranslatedKeyMessage(),
                    mapping == null ? null : Component.translatable(mapping.getName()), style));
            } else if (macro.equals("/t") || macro.equals("/c")) {
                style = style.withHoverEvent(null).withClickEvent(null);
            } else if (macro.startsWith("tooltip:") || macro.startsWith("t:")) {
                int separator = macro.indexOf(':');
                var tooltip = Component.literal(macro.substring(separator + 1));
                style = style.withHoverEvent(new HoverEvent.ShowText(tooltip));
            } else {
                ChatFormatting format = null;
                try {
                    format = ChatFormatting.valueOf(macro.toUpperCase(Locale.ROOT));
                } catch (IllegalArgumentException ignored) {
                    // Unknown Patchouli macros can still supply content elsewhere.
                }
                if (format == null) {
                    format = switch (macro.toLowerCase(Locale.ROOT)) {
                        case "italics" -> ChatFormatting.ITALIC;
                        case "strike" -> ChatFormatting.STRIKETHROUGH;
                        case "obf" -> ChatFormatting.OBFUSCATED;
                        default -> null;
                    };
                }
                if (format == null && macro.length() == 1) format = ChatFormatting.getByCode(macro.charAt(0));
                if (format != null) style = style.applyFormat(format);
                else result.append(Component.literal("$(" + macro + ")").withStyle(style));
            }
            offset = macros.end();
        }
        if (offset < text.length()) result.append(Component.literal(text.substring(offset)).withStyle(style));
        return result;
    }

    static MutableComponent keybindText(String requested, Component label, Component action, net.minecraft.network.chat.Style style) {
        var tooltip = label == null
            ? Component.translatable("hexcasting.guidebook.keybind_missing", requested)
            : Component.translatable("hexcasting.guidebook.keybind", action);
        return (label == null ? Component.literal("N/A") : label.copy())
            .withStyle(style.withHoverEvent(new HoverEvent.ShowText(tooltip)));
    }

    private static Map<String, String> loadTextMacros(ResourceManager resources) {
        // Patchouli's book.json is a server data resource and is not exposed by
        // the client's asset ResourceManager; this small asset mirrors its macros.
        var id = Identifier.fromNamespaceAndPath(HexAPI.MOD_ID, "patchouli_books/thehexbook/macros.json");
        var resource = resources.getResource(id);
        if (resource.isEmpty()) return Map.of();
        try (var reader = resource.get().openAsReader()) {
            var macrosJson = JsonParser.parseReader(reader).getAsJsonObject();
            var macros = new LinkedHashMap<String, String>();
            for (var entry : macrosJson.entrySet()) {
                if (entry.getValue().isJsonPrimitive()) macros.put(entry.getKey(), entry.getValue().getAsString());
            }
            return java.util.Collections.unmodifiableMap(macros);
        } catch (IOException | RuntimeException ignored) {
            return Map.of();
        }
    }

    static String expandMacros(String text, Map<String, String> macros) {
        for (int iteration = 0; iteration < 10; iteration++) {
            var expanded = text;
            for (var macro : macros.entrySet()) expanded = expanded.replace(macro.getKey(), macro.getValue());
            if (expanded.equals(text)) break;
            text = expanded;
        }
        return text;
    }

    private static boolean belongsToCategory(JsonObject entry, Identifier categoryId) {
        return entry != null && entry.has("category") && entry.get("category").getAsString().equals(categoryId.toString());
    }

    private static boolean flagEnabled(JsonObject resource) {
        return resource == null || !resource.has("flag")
            || isFlagEnabled(resource.get("flag").getAsString(), net.neoforged.fml.ModList.get()::isLoaded);
    }

    static boolean isFlagEnabled(String flag, java.util.function.Predicate<String> isModLoaded) {
        if (flag.startsWith("mod:")) return isModLoaded.test(flag.substring("mod:".length()));
        if (flag.equals("hexcasting:any_interop")) return isModLoaded.test("pehkui");
        return false;
    }

    static int pageCount(JsonObject entry) {
        if (!entry.has("pages") || !entry.get("pages").isJsonArray()) return 0;
        var count = 0;
        for (var page : entry.getAsJsonArray("pages")) {
            if (page.isJsonObject() || page.isJsonPrimitive() && page.getAsJsonPrimitive().isString()) count++;
        }
        return count;
    }

    private static List<String> searchTerms(JsonObject entry) {
        var terms = new ArrayList<String>();
        if (entry.has("icon") && entry.get("icon").isJsonPrimitive()) terms.add(entry.get("icon").getAsString());
        if (entry.has("pages") && entry.get("pages").isJsonArray()) {
            for (var pageElement : entry.getAsJsonArray("pages")) {
                if (!pageElement.isJsonObject()) continue;
                var page = pageElement.getAsJsonObject();
                for (var field : List.of("item", "recipe", "recipe2")) {
                    if (page.has(field) && page.get(field).isJsonPrimitive()) terms.add(page.get(field).getAsString());
                }
                if (page.has("recipes") && page.get("recipes").isJsonArray()) {
                    for (var recipe : page.getAsJsonArray("recipes")) if (recipe.isJsonPrimitive()) terms.add(recipe.getAsString());
                }
            }
        }
        return List.copyOf(terms);
    }

    private static String normalizeSearchTerm(String term) {
        return term.toLowerCase(Locale.ROOT).replaceAll("[:_/]+", " ").replaceAll("\\s+", " ").trim();
    }

    private static String stripJsonSuffix(String path) {
        return path.endsWith(".json") ? path.substring(0, path.length() - 5) : path;
    }

    private static void addUniqueAnchorTarget(Map<String, Integer> targets, String key, int page) {
        if (targets.containsKey(key)) targets.put(key, -1);
        else targets.put(key, page);
    }

    static Integer resolveTarget(String target, Map<String, Integer> targets) {
        var direct = targets.get(target);
        if (direct != null) return direct > 0 ? direct : null;
        var separator = target.indexOf('#');
        if (separator < 0) return null;
        var anchor = target.substring(separator + 1);
        var anchored = targets.get("anchor:" + anchor);
        if (anchored != null) return anchored > 0 ? anchored : null;
        if (anchor.endsWith(":readable")) {
            anchored = targets.get("anchor:" + anchor.substring(0, anchor.length() - "readable".length()) + "read");
            if (anchored != null) return anchored > 0 ? anchored : null;
        } else if (anchor.endsWith(":writable")) {
            anchored = targets.get("anchor:" + anchor.substring(0, anchor.length() - "writable".length()) + "write");
            if (anchored != null) return anchored > 0 ? anchored : null;
        }
        var tail = anchor.substring(Math.max(anchor.lastIndexOf('/'), anchor.lastIndexOf(':')) + 1);
        var tailTarget = targets.get("anchor-tail:" + tail);
        return tailTarget != null && tailTarget > 0 ? tailTarget : null;
    }

    private static List<BookResource> list(ResourceManager manager, String path) {
        var prefix = path.endsWith("/") ? path : path + "/";
        return manager.listResources(path, id -> id.getNamespace().equals(HexAPI.MOD_ID) && id.getPath().endsWith(".json"))
            .entrySet().stream().map(entry -> new BookResource(entry.getKey(), entry.getValue(),
                entry.getKey().getPath().substring(prefix.length()))).toList();
    }

    private static List<BookResource> listWithFallback(ResourceManager manager, String localizedPath, String fallbackPath) {
        var byPath = new java.util.LinkedHashMap<String, BookResource>();
        for (var resource : list(manager, fallbackPath)) byPath.put(resource.path(), resource);
        if (!localizedPath.equals(fallbackPath)) {
            for (var resource : list(manager, localizedPath)) byPath.put(resource.path(), resource);
        }
        return List.copyOf(byPath.values());
    }

    private static JsonObject read(Resource resource) {
        try (var reader = resource.openAsReader()) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException | RuntimeException ignored) {
            return null;
        }
    }

    private static int sortNum(BookResource resource) {
        var json = read(resource.resource());
        return json != null && json.has("sortnum") ? json.get("sortnum").getAsInt() : 0;
    }

    private static String string(JsonObject object, String key, String fallback) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : fallback;
    }
}
