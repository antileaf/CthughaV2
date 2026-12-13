package com.cthugha.power;

import com.cthugha.actions.utils.AnonymousAction;
import com.cthugha.cards.cthugha.XianYi;
import com.cthugha.utils.CthughaHelper;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.*;

public class EvanescentRadiancePower extends AbstractPower {
    public static final String POWER_ID = CthughaHelper.makeID(EvanescentRadiancePower.class.getSimpleName());
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);

    public EvanescentRadiancePower(AbstractCreature owner, int amount) {
        this.ID = POWER_ID;
        this.name = powerStrings.NAME;
        this.owner = owner;
        this.amount = amount;
        this.type = AbstractPower.PowerType.DEBUFF;
        this.updateDescription();
        CthughaHelper.loadPowerRegion(this, "Evanescent Radiance");
//        this.img = new Texture("cthughaResources/img/power/219_32.png");
    }

    public void updateDescription() {
        this.description = String.format(powerStrings.DESCRIPTIONS[0], this.amount);
    }

    @Override
    public void onUseCard(AbstractCard card, UseCardAction action) {
        if (card.type == AbstractCard.CardType.ATTACK) {
            this.flash();
            
            this.addToBot(new AnonymousAction(() -> {
                if (!this.owner.hasPower(ArtifactPower.POWER_ID))
                    this.addToTop(new ApplyPowerAction(this.owner, this.owner,
                            new DexterityPower(this.owner, -this.amount)));
                
                this.addToTop(new ApplyPowerAction(this.owner, this.owner,
                        new LoseDexterityPower(this.owner, -this.amount)));
            }));
        }
        
        if (card.type == AbstractCard.CardType.SKILL) {
            this.flash();
            
            this.addToBot(new AnonymousAction(() -> {
                if (!this.owner.hasPower(ArtifactPower.POWER_ID))
                    this.addToTop(new ApplyPowerAction(this.owner, this.owner,
                            new StrengthPower(this.owner, -this.amount)));
                
                this.addToTop(new ApplyPowerAction(this.owner, this.owner,
                        new LoseStrengthPower(this.owner, -this.amount)));
            }));
        }
    }
}
