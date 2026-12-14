package snownee.skillslots.testmod.client;

import java.util.function.IntUnaryOperator;

import org.apache.commons.lang3.mutable.MutableInt;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import snownee.skillslots.client.SkillClientHandler;
import snownee.skillslots.skill.Skill;
import snownee.skillslots.util.ClientProxy;

public final class TestSkillClientHandler<T extends Skill> implements SkillClientHandler<T> {

	@Override
	public void renderGUI(T skill, GuiGraphicsExtractor graphics, float xCenter, float yCenter, float scale, float alpha, int textColor, MutableInt textYOffset) {
		if (alpha <= 0.3F) {
			return;
		}
		float iconScale = 1.5F + scale * 0.25F;
		graphics.pose().pushMatrix();
		graphics.pose().translate(xCenter, yCenter - 6 * (1 + 0.125f * scale));
		graphics.pose().scale(iconScale, iconScale);
		graphics.pose().translate(-8, -8);
		graphics.item(Minecraft.getInstance().player, skill.item, 0, 0, 0);
		graphics.pose().popMatrix();
	}

	@Override
	public void pickColor(T skill, IntUnaryOperator saturationModifier) {
		skill.color = saturationModifier.applyAsInt(ClientProxy.pickItemColor(skill.item, skill.color));
	}
}
