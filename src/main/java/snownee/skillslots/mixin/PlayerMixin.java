package snownee.skillslots.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import snownee.skillslots.duck.SkillSlotsPlayer;
import snownee.skillslots.SkillSlotsHandler;

@Mixin(Player.class)
public class PlayerMixin implements SkillSlotsPlayer {

	@Unique
	private final SkillSlotsHandler skillslots$handler = new SkillSlotsHandler((Player) (Object) this);

	@Override
	public SkillSlotsHandler skillslots$getHandler() {
		return skillslots$handler;
	}

	@Inject(method = "tick", at = @At("HEAD"))
	private void skillslots$tick(CallbackInfo info) {
		skillslots$handler.tick();
	}

	@Inject(method = "readAdditionalSaveData", at = @At("HEAD"))
	private void skillslots$readAdditionalSaveData(ValueInput input, CallbackInfo info) {
		input.child("SkillSlots").ifPresent(skillslots$handler::deserialize);
	}

	@Inject(method = "addAdditionalSaveData", at = @At("HEAD"))
	private void skillslots$addAdditionalSaveData(ValueOutput output, CallbackInfo info) {
		skillslots$handler.serialize(output.child("SkillSlots"));
	}
}
