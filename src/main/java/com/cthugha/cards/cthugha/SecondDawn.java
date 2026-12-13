package com.cthugha.cards.cthugha;

import basemod.BaseMod;
import basemod.cardmods.ExhaustMod;
import basemod.helpers.CardModifierManager;
import com.cthugha.actions.common.BaoYanAction;
import com.cthugha.actions.common.BetterSelectCardsInHandAction;
import com.cthugha.actions.common.ForEachYanZhiJingAction;
import com.cthugha.cards.AbstractCthughaCard;
import com.cthugha.enums.AbstractCardEnum;
import com.cthugha.utils.CthughaHelper;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInDrawPileAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.actions.unique.ExpertiseAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.monsters.ending.SpireSpear;

public class SecondDawn extends AbstractCthughaCard {
    public static final String ID = CthughaHelper.makeID(SecondDawn.class.getSimpleName());
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    private static final String NAME = cardStrings.NAME;
    private static final String DESCRIPTION = cardStrings.DESCRIPTION;
    private static final String IMG_PATH = "cthughaResources/img/card/Second Dawn.png";

    private static final int COST = 1;
    private static final CardType TYPE = CardType.SKILL;
    private static final CardColor COLOR = AbstractCardEnum.CTHUGHA_CARD_COLOR;
    private static final CardRarity RARITY = CardRarity.RARE;
    private static final CardTarget TARGET = CardTarget.NONE;

    public SecondDawn() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, TYPE, COLOR, RARITY, TARGET);

        this.retain = this.selfRetain = true;
        this.exhaust = true;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        this.addToBot(new BetterSelectCardsInHandAction(1,
                cardStrings.EXTENDED_DESCRIPTION[0],
                false,
                false,
                card -> true,
                (cards) -> {
                    for (AbstractCard c : cards) {
                        AbstractCard copy = c.makeStatEquivalentCopy();
                        
                        if (!copy.exhaust)
                            CardModifierManager.addModifier(copy, new ExhaustMod());
                        
                        copy.modifyCostForCombat(-999);
                        
                        this.addToTop(new MakeTempCardInDrawPileAction(copy, 1, false, true));
                    }
                },
                true));
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            this.upgradeName();
            
            this.isInnate = true;
            this.rawDescription = cardStrings.UPGRADE_DESCRIPTION;
            
            this.initializeDescription();
        }
    }
}
