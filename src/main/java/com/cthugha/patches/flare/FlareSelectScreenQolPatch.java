package com.cthugha.patches.flare;

import basemod.ReflectionHacks;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.cthugha.cards.AbstractCthughaCard;
import com.cthugha.characters.Cthugha;
import com.cthugha.utils.CthughaHelper;
import com.cthugha.utils.LanguageHelper;
import com.evacipated.cardcrawl.modthespire.lib.*;
import com.evacipated.cardcrawl.modthespire.patcher.PatchingException;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.screens.select.HandCardSelectScreen;
import com.megacrit.cardcrawl.ui.buttons.PeekButton;
import javassist.CannotCompileException;
import javassist.CtBehavior;
import me.antileaf.signature.utils.SignatureHelper;
import me.antileaf.signature.utils.internal.SignatureHelperInternal;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@SuppressWarnings("unused")
public class FlareSelectScreenQolPatch {
	private static final Logger logger = LogManager.getLogger(FlareSelectScreenQolPatch.class.getName());
	
	@SpirePatch(clz = HandCardSelectScreen.class, method = SpirePatch.CLASS)
	public static class Fields {
		public static SpireField<AbstractCthughaCard> flarePreviewCard = new SpireField<>(() -> null);
		public static SpireField<String> flareMessage = new SpireField<>(() -> null);
	}
	
	@SpirePatch(clz = HandCardSelectScreen.class, method = "open",
			paramtypez = {String.class, int.class, boolean.class, boolean.class,
					boolean.class, boolean.class, boolean.class})
	public static class OpenPatch1 {
		@SpirePostfixPatch
		public static void Postfix(HandCardSelectScreen _inst, String msg, int amount, boolean anyNumber,
								   boolean canPickZero, boolean forTransform, boolean forUpgrade, boolean upTo) {
			Fields.flarePreviewCard.set(_inst, null);
		}
	}
	
	@SpirePatch(clz = HandCardSelectScreen.class, method = "open",
			paramtypez = {String.class, int.class, boolean.class, boolean.class})
	public static class OpenPatch2 {
		@SpirePostfixPatch
		public static void Postfix(HandCardSelectScreen _inst, String msg,
								   int amount, boolean anyNumber, boolean canPickZero) {
			Fields.flarePreviewCard.set(_inst, null);
		}
	}
	
	@SpirePatch(clz = HandCardSelectScreen.class, method = "refreshSelectedCards", paramtypez = {})
	public static class RefreshSelectedCardsPatch {
		@SpirePostfixPatch
		public static void Postfix(HandCardSelectScreen _inst) {
			if (Fields.flarePreviewCard.get(_inst) != null) {
				int currentLevel = CthughaHelper.calculateTotalShunRanLevel(_inst.selectedCards.group);
				
				_inst.selectionReason = LanguageHelper.getShunRanString(
						Fields.flarePreviewCard.get(_inst).availableShunRanLevels(), currentLevel);
				ReflectionHacks.privateMethod(HandCardSelectScreen.class,
						"updateMessage").invoke(_inst);
				
				Fields.flareMessage.set(_inst, CthughaHelper.getFlareMessage(currentLevel));
			}
		}
	}
	
	@SpirePatch(clz = HandCardSelectScreen.class, method = "render",
			paramtypez = {SpriteBatch.class})
	public static class RenderPatch {
		private static class Locator extends SpireInsertLocator {
			@Override
			public int[] Locate(CtBehavior ctBehavior) throws CannotCompileException, PatchingException {
				return LineFinder.findInOrder(ctBehavior,
						new Matcher.MethodCallMatcher(PeekButton.class, "render"));
			}
		}
		
		@SpireInsertPatch(locator = Locator.class)
		public static void Insert(HandCardSelectScreen _inst, SpriteBatch sb) {
			if (Fields.flarePreviewCard.get(_inst) != null) {
				AbstractCthughaCard previewCard = Fields.flarePreviewCard.get(_inst);
				
				previewCard.current_x = previewCard.target_x = 0.2F * Settings.WIDTH;
				previewCard.current_y = previewCard.target_y = 0.5F * Settings.HEIGHT;
				previewCard.drawScale = previewCard.targetDrawScale = 1.0F;
				previewCard.angle = 0.0F;
				previewCard.stopGlowing();
				previewCard.unfadeOut();
				previewCard.lighten(true);
				
				SignatureHelperInternal.forceToShowDescription(previewCard);
				
				previewCard.render(sb);
				
				FontHelper.renderFontCentered(sb,
						FontHelper.buttonLabelFont,
						Fields.flareMessage.get(_inst),
						0.5F * Settings.WIDTH,
						_inst.button.hb.y - _inst.button.hb.height / 2.0F + 6.0F,
						Settings.CREAM_COLOR);
			}
		}
	}
}
