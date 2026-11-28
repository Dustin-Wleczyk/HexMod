package at.petrak.hexcasting.mixin;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.google.common.hash.HashCode;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.common.lib.hex.HexIotaTypes;
import java.util.Optional;

/** 26.3 container prediction hashes transient components despite their deliberately absent disk codec. */
@Mixin(TypedDataComponent.class)
public abstract class MixinTypedDataComponent {
    @Inject(method="encodeValue",at=@At("HEAD"),cancellable=true)
    private <D> void hexcasting$hashNetworkOnly(DynamicOps<D> ops,CallbackInfoReturnable<DataResult<D>> cir){
        // RegistryOps delegates empty() to HashOps. Never supply an encoding for disk/JSON ops.
        if(!(ops.empty() instanceof HashCode))return;
        var component=(TypedDataComponent<?>)(Object)this;
        var id=BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(component.type());
        if(id==null||!id.getNamespace().equals("hexcasting"))return;
        if(id.getPath().equals("needs_purchase"))cir.setReturnValue(DataResult.success(ops.emptyMap()));
        else if(id.getPath().equals("visual_override")){
            var override=(Optional<?>)component.value();
            var value=override.map(type->HexIotaTypes.REGISTRY.getKey((IotaType<?>)type).toString()).orElse("");
            cir.setReturnValue(DataResult.success(ops.createString(value)));
        }
    }
}
