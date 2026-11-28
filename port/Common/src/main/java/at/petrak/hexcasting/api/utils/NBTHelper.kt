@file:JvmName("NBTHelper")

package at.petrak.hexcasting.api.utils

import net.minecraft.advancements.AdvancementHolder
import net.minecraft.nbt.*
import net.minecraft.server.ServerAdvancementManager
import java.util.UUID
import kotlin.jvm.optionals.getOrNull

private fun rawTag(tag: CompoundTag?, key: String): Tag? = tag?.get(key)
private fun matchesType(tag: CompoundTag?, key: String, type: Int): Boolean = rawTag(tag, key)?.getId()?.toInt() == type

fun AdvancementHolder.isChildOf(root: AdvancementHolder, serverAdvancementManager: ServerAdvancementManager): Boolean {
    var current = this
    while (true) {
        if (current == root) return true
        val parent = current.value.parent.getOrNull() ?: return false
        current = serverAdvancementManager.get(parent) ?: return false
    }
}

fun CompoundTag?.hasNumber(key: String): Boolean = rawTag(this, key) is NumericTag
fun CompoundTag?.hasByte(key: String) = matchesType(this, key, Tag.TAG_BYTE.toInt())
fun CompoundTag?.hasShort(key: String) = matchesType(this, key, Tag.TAG_SHORT.toInt())
fun CompoundTag?.hasInt(key: String) = matchesType(this, key, Tag.TAG_INT.toInt())
fun CompoundTag?.hasLong(key: String) = matchesType(this, key, Tag.TAG_LONG.toInt())
fun CompoundTag?.hasFloat(key: String) = matchesType(this, key, Tag.TAG_FLOAT.toInt())
fun CompoundTag?.hasDouble(key: String) = matchesType(this, key, Tag.TAG_DOUBLE.toInt())
fun CompoundTag?.hasLongArray(key: String) = matchesType(this, key, Tag.TAG_LONG_ARRAY.toInt())
fun CompoundTag?.hasIntArray(key: String) = matchesType(this, key, Tag.TAG_INT_ARRAY.toInt())
fun CompoundTag?.hasByteArray(key: String) = matchesType(this, key, Tag.TAG_BYTE_ARRAY.toInt())
fun CompoundTag?.hasCompound(key: String) = matchesType(this, key, Tag.TAG_COMPOUND.toInt())
fun CompoundTag?.hasString(key: String) = matchesType(this, key, Tag.TAG_STRING.toInt())
fun CompoundTag?.hasList(key: String) = matchesType(this, key, Tag.TAG_LIST.toInt())
fun CompoundTag?.hasList(key: String, objType: Int): Boolean {
    val list = rawTag(this, key) as? ListTag ?: return false
    return list.isEmpty() || list.get(0).getId().toInt() == objType
}
fun CompoundTag?.hasList(key: String, objType: Byte): Boolean = hasList(key, objType.toInt())
fun CompoundTag?.hasUUID(key: String): Boolean = (rawTag(this, key) as? IntArrayTag)?.size() == 4
fun CompoundTag?.contains(key: String, id: Byte): Boolean = matchesType(this, key, id.toInt())
fun CompoundTag?.contains(key: String, id: Int): Boolean = matchesType(this, key, id)
fun CompoundTag?.contains(key: String): Boolean = rawTag(this, key) != null

fun CompoundTag?.putBoolean(key: String, value: Boolean) { this?.putBoolean(key, value) }
fun CompoundTag?.putByte(key: String, value: Byte) { this?.putByte(key, value) }
fun CompoundTag?.putShort(key: String, value: Short) { this?.putShort(key, value) }
fun CompoundTag?.putInt(key: String, value: Int) { this?.putInt(key, value) }
fun CompoundTag?.putLong(key: String, value: Long) { this?.putLong(key, value) }
fun CompoundTag?.putFloat(key: String, value: Float) { this?.putFloat(key, value) }
fun CompoundTag?.putDouble(key: String, value: Double) { this?.putDouble(key, value) }
fun CompoundTag?.putLongArray(key: String, value: LongArray) { this?.put(key, LongArrayTag(value)) }
fun CompoundTag?.putIntArray(key: String, value: IntArray) { this?.put(key, IntArrayTag(value)) }
fun CompoundTag?.putByteArray(key: String, value: ByteArray) { this?.put(key, ByteArrayTag(value)) }
fun CompoundTag?.putCompound(key: String, value: CompoundTag) { this?.put(key, value) }
fun CompoundTag?.putString(key: String, value: String) { this?.putString(key, value) }
fun CompoundTag?.putList(key: String, value: ListTag) { this?.put(key, value) }
fun CompoundTag?.putUUID(key: String, value: UUID) {
    val most = value.mostSignificantBits
    val least = value.leastSignificantBits
    this?.put(key, IntArrayTag(intArrayOf((most ushr 32).toInt(), most.toInt(), (least ushr 32).toInt(), least.toInt())))
}
fun CompoundTag?.put(key: String, value: Tag) { this?.put(key, value) }
fun CompoundTag?.remove(key: String) { this?.remove(key) }

@JvmOverloads fun CompoundTag?.getBoolean(key: String, defaultExpected: Boolean = false): Boolean =
    (rawTag(this, key) as? NumericTag)?.byteValue()?.let { it.toInt() != 0 } ?: defaultExpected
@JvmOverloads fun CompoundTag?.getByte(key: String, defaultExpected: Byte = 0): Byte =
    (rawTag(this, key) as? NumericTag)?.byteValue() ?: defaultExpected
@JvmOverloads fun CompoundTag?.getShort(key: String, defaultExpected: Short = 0): Short =
    (rawTag(this, key) as? NumericTag)?.shortValue() ?: defaultExpected
@JvmOverloads fun CompoundTag?.getInt(key: String, defaultExpected: Int = 0): Int =
    (rawTag(this, key) as? NumericTag)?.intValue() ?: defaultExpected
@JvmOverloads fun CompoundTag?.getLong(key: String, defaultExpected: Long = 0): Long =
    (rawTag(this, key) as? NumericTag)?.longValue() ?: defaultExpected
@JvmOverloads fun CompoundTag?.getFloat(key: String, defaultExpected: Float = 0f): Float =
    (rawTag(this, key) as? NumericTag)?.floatValue() ?: defaultExpected
@JvmOverloads fun CompoundTag?.getDouble(key: String, defaultExpected: Double = 0.0): Double =
    (rawTag(this, key) as? NumericTag)?.doubleValue() ?: defaultExpected
fun CompoundTag?.getLongArray(key: String): LongArray? = if (hasLongArray(key)) this!!.getLongArray(key).getOrNull() else null
fun CompoundTag?.getIntArray(key: String): IntArray? = if (hasIntArray(key)) this!!.getIntArray(key).getOrNull() else null
fun CompoundTag?.getByteArray(key: String): ByteArray? = if (hasByteArray(key)) this!!.getByteArray(key).getOrNull() else null
fun CompoundTag?.getCompound(key: String): CompoundTag? = rawTag(this, key) as? CompoundTag
fun CompoundTag?.getString(key: String): String? = (rawTag(this, key) as? StringTag)?.asString()?.getOrNull()
fun CompoundTag?.getList(key: String, objType: Byte): ListTag? = getList(key, objType.toInt())
fun CompoundTag?.getList(key: String, objType: Int): ListTag? =
    (rawTag(this, key) as? ListTag)?.takeIf { it.isEmpty() || it.get(0).getId().toInt() == objType }
fun CompoundTag?.getUUID(key: String): UUID? = (rawTag(this, key) as? IntArrayTag)?.let { it.asUUID }
fun CompoundTag?.get(key: String): Tag? = rawTag(this, key)

@JvmSynthetic
@JvmName("getListByByte")
fun CompoundTag.getList(key: String, objType: Byte): ListTag = getList(key, objType.toInt()) ?: ListTag()

fun CompoundTag.getOrCreateCompound(key: String): CompoundTag =
    (rawTag(this, key) as? CompoundTag) ?: CompoundTag().also { put(key, it) }
fun CompoundTag.getOrCreateList(key: String, objType: Byte): ListTag = getOrCreateList(key, objType.toInt())
fun CompoundTag.getOrCreateList(key: String, objType: Int): ListTag =
    getList(key, objType) ?: ListTag().also { put(key, it) }

val Tag.asBoolean get() = asByte.toInt() == 0
val Tag.asByte get() = (this as? NumericTag)?.byteValue() ?: 0.toByte()
val Tag.asShort get() = (this as? NumericTag)?.shortValue() ?: 0.toShort()
val Tag.asInt get() = (this as? NumericTag)?.intValue() ?: 0
val Tag.asLong get() = (this as? NumericTag)?.longValue() ?: 0L
val Tag.asFloat get() = (this as? NumericTag)?.floatValue() ?: 0F
val Tag.asDouble get() = (this as? NumericTag)?.doubleValue() ?: 0.0
val Tag.asLongArray: LongArray get() = when (this) {
    is LongArrayTag -> LongArray(size()) { get(it).longValue() }
    is IntArrayTag -> IntArray(size()) { get(it).intValue() }.map(Int::toLong).toLongArray()
    is ByteArrayTag -> ByteArray(size()) { get(it).byteValue() }.map(Byte::toLong).toLongArray()
    else -> longArrayOf()
}
val Tag.asIntArray: IntArray get() = when (this) {
    is IntArrayTag -> IntArray(size()) { get(it).intValue() }
    is LongArrayTag -> LongArray(size()) { get(it).longValue() }.map(Long::toInt).toIntArray()
    is ByteArrayTag -> ByteArray(size()) { get(it).byteValue() }.map(Byte::toInt).toIntArray()
    else -> intArrayOf()
}
val Tag.asByteArray: ByteArray get() = when (this) {
    is ByteArrayTag -> ByteArray(size()) { get(it).byteValue() }
    is LongArrayTag -> LongArray(size()) { get(it).longValue() }.map(Long::toByte).toByteArray()
    is IntArrayTag -> IntArray(size()) { get(it).intValue() }.map(Int::toByte).toByteArray()
    else -> byteArrayOf()
}
val Tag.asCompound get() = this as? CompoundTag ?: CompoundTag()
val Tag.asList get() = this as? ListTag ?: ListTag()
val Tag.asUUID: UUID get() {
    val array = (this as? IntArrayTag)?.let { IntArray(it.size()) { index -> it.get(index).intValue() } } ?: return UUID(0, 0)
    if (array.size != 4) return UUID(0, 0)
    val most = (array[0].toLong() shl 32) or (array[1].toLong() and 0xffffffffL)
    val least = (array[2].toLong() shl 32) or (array[3].toLong() and 0xffffffffL)
    return UUID(most, least)
}
