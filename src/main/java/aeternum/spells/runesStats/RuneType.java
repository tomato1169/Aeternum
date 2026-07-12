package aeternum.spells.runesStats;

import aeternum.players.ElementSelection;
import aeternum.players.ElementSpellsSelection;
import lombok.Getter;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Getter
public enum RuneType {
    QUICK_CAST("Быстрый каст", SpellType.PROJECTILE, 34), // null = все спеллы

    AIR_BARRIER("Барьер ветра",
            Collections.singletonList(ElementSpellsSelection.Spells.AIRAREA), 10),
    AIR_REPULSION("Порыв ветра",
            Collections.singletonList(ElementSpellsSelection.Spells.AIRAREA), 11),
    AIR_RANDOM("Случайное перемещение",
            Collections.singletonList(ElementSpellsSelection.Spells.AIRAREA), 12),
    AIR_TREEECHARGES("Тройной залп",
            Collections.singletonList(ElementSpellsSelection.Spells.AIRBALL), 13),
    AIR_TOSSING("Подкидывание",
            Collections.singletonList(ElementSpellsSelection.Spells.AIRBALL), 14),
    AIR_NODECREASE("Неуменьшение урона",
            Collections.singletonList(ElementSpellsSelection.Spells.AIRBALL), 15),
    EARTH_DAMAGEUP("Увелечение урона",
            Collections.singletonList(ElementSpellsSelection.Spells.EARTHSPIKE), 16),
    EARTH_WIDE("Широкая волна",
            Collections.singletonList(ElementSpellsSelection.Spells.EARTHSPIKE), 17),
    EARTH_GUIDED("Перемещение",
            Collections.singletonList(ElementSpellsSelection.Spells.EARTHSPIKE), 18),
    EARTH_REDUCEDARMOR("Разрыв брони",
            Collections.singletonList(ElementSpellsSelection.Spells.EARTHBALL), 19),
    EARTH_MAGNETIZM("Магнит",
            Collections.singletonList(ElementSpellsSelection.Spells.EARTHBALL), 20),
    EARTH_HEAVYBLOW("Оглушение",
            Collections.singletonList(ElementSpellsSelection.Spells.EARTHBALL), 21),
    FIRE_WALL("Огненная стена",
            Collections.singletonList(ElementSpellsSelection.Spells.FIREAREA), 22),
    FIRE_LABYRINTH("Огненный лабиринт",
            Collections.singletonList(ElementSpellsSelection.Spells.FIREAREA), 23),
    FIRE_SPARKS("Огненные искры",
            Collections.singletonList(ElementSpellsSelection.Spells.FIREAREA), 24),
    FIRE_WIDEWALL("Широкая стена",
            Collections.singletonList(ElementSpellsSelection.Spells.FIREAREA), 25),
    FIRE_BURN("Горение",
            Collections.singletonList(ElementSpellsSelection.Spells.FIREBALL), 26),
    FIRE_EXPLOSIONAREA("Взрыв",
            Collections.singletonList(ElementSpellsSelection.Spells.FIREBALL), 27),
    FIRE_BURNAREA("Горение в радиусе",
            Collections.singletonList(ElementSpellsSelection.Spells.FIREBALL), 28),
    ICE_SLIDE("Гладь",
            Collections.singletonList(ElementSpellsSelection.Spells.ICEAREA), 29),
    ICE_HEAL("Лечение",
            Collections.singletonList(ElementSpellsSelection.Spells.ICEAREA), 30),
    ICE_SLOW("Заморозка",
            Collections.singletonList(ElementSpellsSelection.Spells.ICEBALL), 31),
    ICE_EXPLOSIONAREA("Заморозка в радиусе",
            Collections.singletonList(ElementSpellsSelection.Spells.ICEBALL), 32),
    ICE_FRAILTY("Заморозка",
            Collections.singletonList(ElementSpellsSelection.Spells.ICEBALL), 33);






    private final String displayName;
    private final Object compatibility; // Element, SpellType, List<Spells> или null
    private final int id;

    RuneType(String displayName, Object compatibility, int idItem) {
        this.displayName = displayName;
        this.compatibility = compatibility;
        this.id = idItem;
    }

    public boolean isIdRune(ElementSpellsSelection.Spells spell, int id){
        if(isCompatibleWith(spell)){
            return id == this.id;
        }
        return false;
    }


    public boolean isCompatibleWith(ElementSpellsSelection.Spells spell) {
        return switch (compatibility) {
            case null -> true;
            case SpellType spellType ->
                    ElementSpellsSelection.SPELLS_ELEMENT.get(spell).spellType() == compatibility;
            case List list ->
                    ((List<ElementSpellsSelection.Spells>) compatibility).contains(spell);
            default -> false;
        };

    }

}