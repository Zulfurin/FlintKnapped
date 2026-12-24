
package com.zulfurin.flintknapped.registry;

import com.zulfurin.flintknapped.FlintKnapped;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(
                    Registries.SOUND_EVENT,
                    FlintKnapped.MODID
            );

    public static final DeferredHolder<SoundEvent, SoundEvent> KNAPPING_STRIKE =
            SOUND_EVENTS.register("knapping.strike",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.fromNamespaceAndPath(
                                    FlintKnapped.MODID,
                                    "knapping.strike"
                            )
                    ));

    public static final DeferredHolder<SoundEvent, SoundEvent> KNAPPING_SNAP =
            SOUND_EVENTS.register("knapping.snap",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.fromNamespaceAndPath(
                                    FlintKnapped.MODID,
                                    "knapping.snap"
                            )
                    ));
}
