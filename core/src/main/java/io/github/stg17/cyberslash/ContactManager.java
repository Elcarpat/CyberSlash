package io.github.stg17.cyberslash;

import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.Array;

import java.util.ArrayList;
import java.util.List;

public class ContactManager implements ContactListener {
    private final Array<Body> bodiesToRemove;
    private final List<Monster> monstersToRemove;
    private Player player;

    public ContactManager() {
        this.bodiesToRemove = new Array<>();
        this.monstersToRemove = new ArrayList<>();
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Array<Body> getBodiesToRemove() {
        return bodiesToRemove;
    }

    public List<Monster> getMonstersToRemove() {
        return monstersToRemove;
    }

    public void clearBodiesToRemove() {
        bodiesToRemove.clear();
    }

    public void clearMonstersToRemove() {
        monstersToRemove.clear();
    }

    @Override
    public void beginContact(Contact contact) {
        Object userDataA = contact.getFixtureA().getBody().getUserData();
        Object userDataB = contact.getFixtureB().getBody().getUserData();

        handlePlayerItemContact(userDataA, userDataB, contact);
        handleWeaponMonsterContact(userDataA, userDataB, contact);
        handleBulletWallContact(userDataA, userDataB, contact);
    }

    private void handlePlayerItemContact(Object userDataA, Object userDataB, Contact contact) {
        if (!(userDataA instanceof Player || userDataB instanceof Player)) {
            return;
        }

        Player p = userDataA instanceof Player ? (Player) userDataA : (Player) userDataB;
        Object otherObject = userDataA instanceof Player ? userDataB : userDataA;

        if (otherObject instanceof Item && p.getItem() == null) {
            Item item = (Item) otherObject;
            if (!item.isInInventory()) {
                p.collectItem(item);
                item.setInInventory(true);
                bodiesToRemove.add(item.getBody());
            }
        }

        if (otherObject instanceof Gold) {
            Gold gold = (Gold) otherObject;
            gold.collect(p);
            bodiesToRemove.add(gold.getBody());
        }

        if (otherObject instanceof Xp) {
            Xp xp = (Xp) otherObject;
            xp.collect(p);
            bodiesToRemove.add(xp.getBody());
        }
    }

    private void handleWeaponMonsterContact(Object userDataA, Object userDataB, Contact contact) {
        if (!((userDataA instanceof Weapon && userDataB instanceof Monster) ||
              (userDataA instanceof Monster && userDataB instanceof Weapon))) {
            return;
        }

        Weapon weapon = userDataA instanceof Weapon ? (Weapon) userDataA : (Weapon) userDataB;
        Monster monster = userDataA instanceof Monster ? (Monster) userDataA : (Monster) userDataB;

        int damage = (int) weapon.getDamage();
        float remainingHp = monster.takeDamage(damage);

        if (weapon instanceof Revolver) {
            Body bulletBody = contact.getFixtureA().getBody().getUserData() == weapon ?
                contact.getFixtureA().getBody() : contact.getFixtureB().getBody();
            ((Revolver) weapon).removeBulletOnContact(bulletBody);
        }

        if (remainingHp <= 0 && !monstersToRemove.contains(monster)) {
            monstersToRemove.add(monster);
            if (player != null) {
                player.setGold(player.getGold() + (int)(1 * player.getGoldGain()));
                player.setExperience(player.getExperience() + (20 * player.getXpGain()));
            }
        }
    }

    private void handleBulletWallContact(Object userDataA, Object userDataB, Contact contact) {
        // Revolver bullets
        if ((userDataA instanceof Revolver && "Wall".equals(userDataB)) ||
            ("Wall".equals(userDataA) && userDataB instanceof Revolver)) {

            Revolver revolver = userDataA instanceof Revolver ? (Revolver) userDataA : (Revolver) userDataB;
            Body bulletBody = userDataA instanceof Revolver ?
                contact.getFixtureA().getBody() : contact.getFixtureB().getBody();
            revolver.removeBulletOnContact(bulletBody);
        }

        // Sniper bullets
        if ((userDataA instanceof Sniper && "Wall".equals(userDataB)) ||
            ("Wall".equals(userDataA) && userDataB instanceof Sniper)) {

            Sniper sniper = userDataA instanceof Sniper ? (Sniper) userDataA : (Sniper) userDataB;
            Body bulletBody = userDataA instanceof Sniper ?
                contact.getFixtureA().getBody() : contact.getFixtureB().getBody();
            sniper.removeBulletOnContact(bulletBody);
        }
    }

    @Override
    public void endContact(Contact contact) {}

    @Override
    public void preSolve(Contact contact, Manifold manifold) {}

    @Override
    public void postSolve(Contact contact, ContactImpulse contactImpulse) {}
}

