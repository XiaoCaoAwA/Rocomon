{
  onStart(pokemon) {
    this.effectState.copiedAbilities = [];
  },

  onAfterMove(source, target, move) {
    if (!source || !source.hp || !move) {
      return;
    }

    if (move.category === "Status") {
      return;
    }

    const damage = Math.max(
      1,
      Math.floor(source.baseMaxhp / 20)
    );

    this.add(
      "-activate",
      source,
      "ability: pmmodemingjiyuyueliang"
    );

    this.damage(
      damage,
      source,
      source,
      this.dex.abilities.get("pmmodemingjiyuyueliang")
    );
  },

  onSourceAfterFaint(length, target, source, effect) {
    if (!source || !target || !effect) {
      return;
    }

    if (effect.effectType !== "Move") {
      return;
    }

    const targetAbility = target.getAbility();

    if (
      !targetAbility ||
      !targetAbility.id ||
      targetAbility.id === "noability" ||
      targetAbility.id === source.ability ||
      (
        targetAbility.flags &&
        targetAbility.flags.notrace
      )
    ) {
      return;
    }

    const abilityId = targetAbility.id;
    const copiedAbilities = this.effectState.copiedAbilities || [];

    if (copiedAbilities.includes(abilityId)) {
      return;
    }

    const success = source.addVolatile(
      `ability:${abilityId}`,
      source
    );

    if (!success) {
      return;
    }

    copiedAbilities.push(abilityId);
    this.effectState.copiedAbilities = copiedAbilities;

    this.add(
      "-activate",
      source,
      "ability: pmmodemingjiyuyueliang"
    );

    this.add(
      "-message",
      `${source.name} 记住了 ${target.name} 的特性：${targetAbility.name}！`
    );
  },

  flags: {},

  name: "pmmodemingjiyuyueliang",

  rating: 5,

  num: 10004,
}
