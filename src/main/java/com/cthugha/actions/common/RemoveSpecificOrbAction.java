//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//

package com.cthugha.actions.common;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.orbs.AbstractOrb;

public class RemoveSpecificOrbAction extends AbstractGameAction {
    private AbstractOrb orb;

    public RemoveSpecificOrbAction(AbstractOrb orb, float duration) {
        this.duration = this.startDuration = duration;
        this.orb = orb;
        this.actionType = ActionType.DAMAGE;
    }
    
    public RemoveSpecificOrbAction(AbstractOrb orb) {
        this(orb, Settings.ACTION_DUR_XFAST);
    }

    public void update() {
        if (this.duration == this.startDuration && this.orb != null) {
            AbstractDungeon.player.orbs.remove(this.orb);
            AbstractDungeon.player.orbs.add(0, this.orb);
            AbstractDungeon.player.removeNextOrb();
        }

        this.tickDuration();
    }
}
