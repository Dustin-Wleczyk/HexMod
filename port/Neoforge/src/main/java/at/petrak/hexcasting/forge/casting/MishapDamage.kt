package at.petrak.hexcasting.forge.casting

import at.petrak.hexcasting.ktxt.*
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.LivingEntity

object MishapDamage {
    @JvmStatic
    fun hurt(entity: LivingEntity, source: DamageSource, amount: Float) {
        val level = entity.level() as? ServerLevel ?: return
        entity.setHurtWithStamp(source, entity.level().gameTime)

        val targetHealth = entity.health - amount
        if (entity.invulnerableTime > 10) {
            val lastHurt = entity.lastHurt
            if (lastHurt < amount)
                entity.invulnerableTime = 0
            else
                entity.lastHurt -= amount
        }
        if (!entity.hurtServer(level, source, amount) &&
            !entity.isInvulnerableTo(level, source) &&
            !entity.level().isClientSide &&
            !entity.isDeadOrDying
        ) {

            // Ok, if you REALLY don't want to play nice...
            entity.health = targetHealth
            entity.markHurt()

            if (entity.isDeadOrDying) {
                if (!entity.checkTotemDeathProtection(source)) {
                    val sound = entity.deathSoundAccessor
                    if (sound != null) {
                        entity.playSound(sound, entity.soundVolumeAccessor, entity.voicePitch)
                    }
                    entity.die(source)
                }
            } else {
                entity.playHurtSound(source)
            }
        }
    }
}
