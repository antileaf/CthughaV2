package com.cthugha.utils;

import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.UIStrings;

import java.util.ArrayList;

public abstract class LanguageHelper {
	public static UIStrings shunRanUIStrings = CardCrawlGame.languagePack.getUIString(
			CthughaHelper.makeID("ShunRan"));

	public static String getShunRanString(ArrayList<Integer> levels, int currentLevel) {
		return String.format(shunRanUIStrings.TEXT[0],
				levels.stream()
						.map(x -> x <= currentLevel ? "[#5b9bd5]" + x + "[]" : String.valueOf(x))
						.reduce((a, b) -> a + "/" + b)
						.orElse(""));
	}
}
