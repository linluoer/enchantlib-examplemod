package com.enchantlib.examplemod.fabric;

import com.enchantlib.examplemod.ExampleModEnchantments;
import com.enchantlib.examplemod.enchantment.EchoMarkEnchantment;
import com.enchantlib.examplemod.enchantment.FrostEnchantment;
import com.enchantlib.examplemod.enchantment.RetributionEnchantment;
import com.enchantlib.examplemod.enchantment.SilentPactEnchantment;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;

/**
 * Fabric 平台入口。
 *
 * <p>注册 Fabric 平台特有的事件（AFTER_DAMAGE / AFTER_DEATH），
 * 将事件桥接到 common 模块中对应附魔的静态处理方法。</p>
 *
 * <p>附魔本身通过 {@code enchantlib:enchantments} entrypoint 由 EnchantLib 自动发现，
 * 本类仅负责平台事件的桥接。</p>
 */
public final class ExampleModFabric implements ModInitializer {

	@Override
	public void onInitialize() {
		// AFTER_DAMAGE 事件桥接 → 回敬、音痕
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, amount, blockedDamage, blocked) -> {
			RetributionEnchantment.onAfterDamage(entity, source, amount, blockedDamage, blocked);
			EchoMarkEnchantment.onAfterDamage(entity, source, amount, blockedDamage, blocked);
		});

		// AFTER_DEATH 事件桥接 → 静默契约、冰霜
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			SilentPactEnchantment.onAfterDeath(entity, source);
			FrostEnchantment.onAfterDeath(entity, source);
		});
	}
}
