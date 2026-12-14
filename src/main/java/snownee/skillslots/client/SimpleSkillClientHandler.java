package snownee.skillslots.client;

import java.util.function.IntUnaryOperator;

import org.apache.commons.lang3.mutable.MutableInt;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.player.Player;
import snownee.skillslots.skill.SimpleSkill;
import snownee.skillslots.skill.SkillData;
import snownee.skillslots.util.ClientProxy;

public class SimpleSkillClientHandler implements SkillClientHandler<SimpleSkill> {
	@Override
	public void renderGUI(SimpleSkill skill, GuiGraphicsExtractor graphics, float xCenter, float yCenter, float scale, float alpha, int textColor, MutableInt textYOffset) {
		Minecraft mc = Minecraft.getInstance();
		SkillData data = SkillData.of(skill.item);
		if (alpha > 0.3F) {
			float yCenter2 = yCenter - 6 * (1 + 0.125f * scale);
			scale = (1.5F + scale * 0.25F) * data.iconScale();
			graphics.pose().pushMatrix();
			graphics.pose().translate(xCenter, yCenter2);
			graphics.pose().scale(scale, scale);
			graphics.pose().translate(-8, -8);
			graphics.item(mc.player, skill.item, 0, 0, 0);
			graphics.pose().popMatrix();
		}

		int count = data.alternativeAmount().orElse(skill.item.getCount());
		if (count != 1) {
			graphics.pose().pushMatrix();
			graphics.pose().translate(xCenter, yCenter + 10);
			graphics.pose().scale(0.75f, 0.75f);
			graphics.text(mc.font, Integer.toString(count), 6, -12, textColor);
			graphics.pose().popMatrix();
		}
	}

	@Override
	public void pickColor(SimpleSkill skill, IntUnaryOperator saturationModifier) {
		skill.color = saturationModifier.applyAsInt(ClientProxy.pickItemColor(skill.item, skill.color));
	}

	@Override
	public float getDisplayChargeProgress(SimpleSkill skill, Player player, float pTicks) {
		int duration = skill.getChargeDuration(player);
		if (duration == 0) {
			float progress = player.getCooldowns().getCooldownPercent(skill.item, pTicks);
			return 1 - progress;
		}
		return SkillClientHandler.super.getDisplayChargeProgress(skill, player, pTicks);
	}
}
