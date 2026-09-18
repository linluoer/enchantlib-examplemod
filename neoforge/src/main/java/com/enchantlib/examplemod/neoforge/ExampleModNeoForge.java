package com.enchantlib.examplemod.neoforge;

import com.enchantlib.api.EnchantmentApi;
import com.enchantlib.examplemod.ExampleModEnchantments;
import com.enchantlib.examplemod.enchantment.EchoMarkEnchantment;
import com.enchantlib.examplemod.enchantment.FrostEnchantment;
import com.enchantlib.examplemod.enchantment.RetributionEnchantment;
import com.enchantlib.examplemod.enchantment.SilentPactEnchantment;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * NeoForge 平台入口。
 *
 * <p>与 Fabric 端不同，NeoForge 没有任意 key 的 entrypoint 扫描，
 * 因此在构造器中显式调用 {@link EnchantmentApi#register(Object...)} 入册附魔入口。</p>
 *
 * <p>同时注册 NeoForge 平台特有的事件（LivingDamageEvent.Post / LivingDeathEvent），
 * 将事件桥接到 common 模块中对应附魔的静态处理方法。</p>
 */
@Mod(ExampleModEnchantments.MOD_ID)
public final class ExampleModNeoForge {

	public ExampleModNeoForge(IEventBus modEventBus) {
		// 显式注册附魔入口（NeoForge 无 entrypoint 自动扫描）
		EnchantmentApi.register(new ExampleModEnchantments());

		// LivingDamageEvent.Post → AFTER_DAMAGE 桥接（回敬、音痕）
		NeoForge.EVENT_BUS.addListener(LivingDamageEvent.Post.class, event -> {
			float blockedDamage = event.getBlockedDamage();
			boolean blocked = blockedDamage > 0;
			RetributionEnchantment.onAfterDamage(
				event.getEntity(), event.getSource(), event.getOriginalDamage(), blockedDamage, blocked);
			EchoMarkEnchantment.onAfterDamage(
				event.getEntity(), event.getSource(), event.getOriginalDamage(), blockedDamage, blocked);
		});

		// LivingDeathEvent → AFTER_DEATH 桥接（静默契约、冰霜）
		NeoForge.EVENT_BUS.addListener(LivingDeathEvent.class, event -> {
			SilentPactEnchantment.onAfterDeath(event.getEntity(), event.getSource());
			FrostEnchantment.onAfterDeath(event.getEntity(), event.getSource());
		});
	}
}
