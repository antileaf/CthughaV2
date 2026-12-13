package com.cthugha.actions.common;

import basemod.ReflectionHacks;
import com.cthugha.Cthugha_Core;
import com.cthugha.cards.AbstractCthughaCard;
import com.cthugha.cards.colorless.BurnEssence;
import com.cthugha.cards.cthugha.CastleOfTheSun;
import com.cthugha.cards.cthugha.FuZhuoShangHuan;
import com.cthugha.cards.cthugha.IntercalateBurn;
import com.cthugha.cards.cthugha.ZhaoZhuoShangTianQue;
import com.cthugha.patches.flare.FlareSelectScreenQolPatch;
import com.cthugha.utils.LanguageHelper;
import com.cthugha.utils.CthughaHelper;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.utility.WaitAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.cards.status.Burn;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.screens.select.HandCardSelectScreen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.stream.Collectors;

public class FlareAction extends AbstractGameAction {
	private final AbstractCthughaCard card;
	private final ArrayList<AbstractCard> tempHand;
	private final ArrayList<AbstractCard> selected;

	public FlareAction(AbstractCthughaCard card, boolean skipSelection) {
		this.card = card;
		this.tempHand = new ArrayList<>();
		this.selected = new ArrayList<>();

		this.source = AbstractDungeon.player;
		this.duration = this.startDuration = Settings.ACTION_DUR_XFAST;
		this.actionType = ActionType.EXHAUST;
	}
	
	public FlareAction(AbstractCthughaCard card) {
		this(card, false);
	}

	@Override
	public void update() {
		if (this.duration == this.startDuration) {
			this.addToTop(new WaitAction(0.05F)); // 并非诗人

			this.tempHand.addAll(AbstractDungeon.player.hand.group.stream()
					.filter(c -> c == this.card || !CthughaHelper.isBurnCard(c))
					.collect(Collectors.toCollection(ArrayList::new)));

			if (this.card.skipFlareSelection() ||
					this.tempHand.size() == AbstractDungeon.player.hand.size()) {
				this.tempHand.clear();
				this.flare();
				this.isDone = true;
				
				this.triggerOnFlareEffects();
				
				return;
			}

			AbstractDungeon.player.hand.group.removeAll(this.tempHand);

			AbstractDungeon.handCardSelectScreen.open(
					LanguageHelper.getShunRanString(this.card.availableShunRanLevels(), 0),
					AbstractDungeon.player.hand.group.size(),
					true,
					true,
					false,
					false);
			
			FlareSelectScreenQolPatch.Fields.flarePreviewCard.set(
					AbstractDungeon.handCardSelectScreen, this.card);
			FlareSelectScreenQolPatch.Fields.flareMessage.set(
					AbstractDungeon.handCardSelectScreen, CthughaHelper.getFlareMessage(0));

			if (!(this.card instanceof CastleOfTheSun)) {
				ArrayList<AbstractCard> defaultSelection = this.defaultSelection();
				AbstractDungeon.handCardSelectScreen.selectedCards.group.addAll(defaultSelection);
				defaultSelection.forEach(c -> {
					AbstractDungeon.player.hand.group.remove(c);
					c.setAngle(0.0F, false);
				});

				ReflectionHacks.privateMethod(HandCardSelectScreen.class, "refreshSelectedCards")
						.invoke(AbstractDungeon.handCardSelectScreen);
				AbstractDungeon.player.hand.refreshHandLayout();
			}

			this.tickDuration();
			return;
		}

		if (!AbstractDungeon.handCardSelectScreen.wereCardsRetrieved) {
			this.selected.addAll(AbstractDungeon.handCardSelectScreen.selectedCards.group);

			this.flare();
			this.returnCards();

			AbstractDungeon.handCardSelectScreen.wereCardsRetrieved = true;
			AbstractDungeon.handCardSelectScreen.selectedCards.group.clear();
			this.isDone = true;
			
			this.triggerOnFlareEffects();
		}

		this.tickDuration();
	}

	private void flare() {
		int level = this.selected.stream()
				.mapToInt(CthughaHelper::getShunRanLevel)
				.sum();

		int fz = this.selected.stream()
				.filter(c -> c instanceof AbstractCthughaCard)
				.mapToInt(c -> ((AbstractCthughaCard) c).modifyFlareLevel())
				.max()
				.orElse(-1);

		if (fz != -1)
			level = fz;

		for (AbstractCard c : this.selected)
			if (c instanceof AbstractCthughaCard) {
				AbstractCthughaCard ac = (AbstractCthughaCard) c;

				ac.onFlareSelectedBy(this.card);

				if (ac.cancelFlare()) {
					AbstractDungeon.player.hand.group.addAll(this.selected);
					this.selected.clear();
					return;
				}
			}

		for (AbstractCard c : this.selected)
			AbstractDungeon.player.hand.moveToExhaustPile(c);

		Cthugha_Core.logger.info("ShunRan level: {}", level);
		this.card.onFlare(level);
		
		this.card.triggerShunRanAndUpdateBgImg();

		if ((this.card.shunRan > -1 && level >= this.card.shunRan) ||
				(this.card.secondaryShunRan > -1 && level >= this.card.secondaryShunRan))
			this.card.hasTriggeredShunRanThisTurn = true;
	}

	private void returnCards() {
		AbstractDungeon.player.hand.group.addAll(this.tempHand);
		this.tempHand.clear();
		AbstractDungeon.player.hand.refreshHandLayout();
	}
	
	private int getPriority(AbstractCard c) {
		if (c instanceof Burn)
			return 0;
		else if (c instanceof BurnEssence)
			return 1;
		else if (c instanceof ZhaoZhuoShangTianQue)
			return 2;
		else if (c instanceof FuZhuoShangHuan)
			return 4;
		else
			return 3;
	}
	
	private ArrayList<AbstractCard> tryToReachLevelInternal(int level, int priority) {
		ArrayList<AbstractCard> cards = AbstractDungeon.player.hand.group.stream()
				.filter(CthughaHelper::isBurnCard)
				.filter(c -> this.getPriority(c) <= priority)
				.sorted((c1, c2) ->
						Integer.compare(this.getPriority(c1), this.getPriority(c2)))
				.collect(Collectors.toCollection(ArrayList::new));
		
		for (AbstractCard c : cards)
			if (c instanceof AbstractCthughaCard &&
					((AbstractCthughaCard) c).modifyFlareLevel() == level)
				return new ArrayList<>(Collections.singletonList(c));
		
		int t2 = 0, t1 = 0;
		for (AbstractCard c : cards) {
			if (c instanceof ZhaoZhuoShangTianQue)
				continue;
			
			int tmp = CthughaHelper.getShunRanLevel(c);
			if (tmp == 2)
				t2++;
			else if (tmp == 1)
				t1++;
		}
		
		if (t2 * 2 + t1 < level) { // No solution
			for (AbstractCard c : cards)
				if (c instanceof AbstractCthughaCard &&
						((AbstractCthughaCard) c).modifyFlareLevel() >= level)
					return new ArrayList<>(Collections.singletonList(c));
			
			return null;
		}
		
		ArrayList<AbstractCard> result = new ArrayList<>();
		
		if (level % 2 > t1) {
			t2 = (level + 1) / 2;
		}
		else {
			t2 = Math.min(t2, level / 2);
			t1 = level - t2 * 2;
		}
		
		for (AbstractCard c : cards) {
			if (c instanceof ZhaoZhuoShangTianQue)
				continue;
			
			int tmp = CthughaHelper.getShunRanLevel(c);
			if (tmp == 2 && t2 > 0) {
				result.add(c);
				t2--;
			}
			else if (tmp == 1 && t1 > 0) {
				result.add(c);
				t1--;
			}
			
			if (t1 == 0 && t2 == 0)
				break;
		}
		
		return result;
	}

	private ArrayList<AbstractCard> tryToReachLevel(int level) {
		for (int priority = 0; priority <= 3; priority++) {
			ArrayList<AbstractCard> result = this.tryToReachLevelInternal(level, priority);
			if (result != null)
				return result;
		}
		
		for (AbstractCard c : AbstractDungeon.player.hand.group)
			if (c instanceof FuZhuoShangHuan)
				return new ArrayList<>(Collections.singletonList(c));
		
		return null;
	}

	private ArrayList<AbstractCard> defaultSelection() {
		if (this.card.secondaryShunRan != -1) {
			ArrayList<AbstractCard> tmp = this.tryToReachLevel(this.card.secondaryShunRan);
			if (tmp != null)
				return tmp;
		}

		if (this.card.shunRan != -1) {
			ArrayList<AbstractCard> tmp = this.tryToReachLevel(this.card.shunRan);
			if (tmp != null)
				return tmp;
		}

		return new ArrayList<>();
	}
	
	private void triggerOnFlareEffects() {
		for (CardGroup group : new CardGroup[] {
				AbstractDungeon.player.drawPile, AbstractDungeon.player.discardPile,
				AbstractDungeon.player.exhaustPile, AbstractDungeon.player.hand}) {
			for (AbstractCard c : group.group)
				if (c instanceof IntercalateBurn)
					((IntercalateBurn) c).onTriggeredFlare();
		}
	}
}
