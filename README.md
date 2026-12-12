# MoreFire

MoreFire 会自动管理所有已注册的 `BaseFireBlock` 子类。营火、火把和灯笼不在管理范围内。

## KubeJS 集成

KubeJS 是可选的运行时依赖。安装 KubeJS 后，参考兼容脚本会随 Mod JAR 一起提供，并自动从 `kubejs/server_scripts` 加载。项目中的 `kubejs/server_scripts` 目录是用于整合包开发的可编辑副本；除非明确需要覆盖，否则不要再次复制一份。

内置兼容内容完全由脚本实现：MoreFire 不会在 Java 代码中硬编码六种参考火焰的 ID。其他火焰方块也可以使用相同的 API 进行配置。

```js
MoreFire.get('minecraft:fire')
  .setEntityFireColor('#FF6A00')
  .setAutoEntityFireColor(true)
  .setUseVanillaEntityFireAnimation(true)
  .setBlockWaterExtinguish(false)
  .setEntityWaterExtinguish(false)
  .setDamage(2.0)
  .setFireTicks(200)
```

### 实体火焰动画

`.setUseVanillaEntityFireAnimation(true)` 只改变实体着火时的显示方式，不会取消 MoreFire 的燃烧时间、伤害、属性修饰器或灭火规则。启用后使用 Minecraft 原版火焰动画、材质和颜色：

```js
MoreFire.get('minecraft:fire')
  .setUseVanillaEntityFireAnimation(true)
```

该选项默认是 `false`。关闭时，自定义火焰使用基于原版火焰素材生成的灰度动画，并按照 `setEntityFireColor(...)` 或 `setDefinitionColor(...)` 染色。它只影响实体身上的火焰，不影响火焰方块自身的贴图。

`setBlockWaterExtinguish(false)` 不会给火焰附加水方块，而是阻止水替换该火焰；特殊火焰方块仍可直接替换水方块放置。`setEntityWaterExtinguish(false)` 时，实体着火进入水中仍会保持燃烧、燃烧动画和持续伤害，但燃烧时间仍按火焰配置正常倒计时结束，并且不会再反复播放水中熄灭音效。

实体在自定义火焰中死亡时，死亡动画期间会继续保留该火焰的颜色与外观，直到实体被移除或剩余燃烧时间归零。

### 灭火规则

四个开关分别控制火焰方块和被火焰点燃的实体：

- `setBlockRainExtinguish(true)`：火焰方块可以被雨扑灭。
- `setBlockWaterExtinguish(true)`：水可以替换并扑灭火焰方块；静态水和流动水都适用。
- `setEntityRainExtinguish(true)`：被该火焰点燃的实体可以被雨扑灭。
- `setEntityWaterExtinguish(true)`：被该火焰点燃的实体可以被水扑灭。

设为 `false` 时，会阻止对应的灭火行为。实体着火的雨水判定会同时检查实体所在位置和实体顶部。

火焰伤害类型默认不修改，沿用原版 `minecraft:in_fire`。需要使用数据包或其他 Mod 已注册的伤害类型时，可以在脚本中指定；找不到该类型时会安全回退到 `minecraft:in_fire`：

```js
MoreFire.get('minecraft:soul_fire').setDamageType('minecraft:in_fire')
MoreFire.get('minecraft:fire').clearDamageType()
```

实体持续燃烧期间的原版伤害也会经过同一个定义和 `MoreFireEvents.damage` 事件，不会额外叠加一份原版 `on_fire` 伤害。

属性修饰器支持 `addition`、`multiply_base` 和 `multiply_total` 三种运算方式：

```js
MoreFire.get('minecraft:soul_fire').addAttributeModifier({
  attribute: 'minecraft:generic.movement_speed',
  uuid: 'morefire:soul_fire_slow',
  operation: 'multiply_total',
  amount: -0.2
})

MoreFire.get('minecraft:soul_fire').addDynamicAttributeModifier({
  attribute: 'minecraft:generic.attack_damage',
  uuid: 'morefire:soul_fire_damage',
  operation: 'addition',
  amount: event => Math.min(10, event.remainingFireTicks / 20)
})
```

实体公开 API 如下：

```js
MoreFire.getBurningFire(entity)
MoreFire.getFireTime(entity)
MoreFire.getFireTime(entity, 'minecraft:fire')
MoreFire.setFireTime(entity, 'minecraft:soul_fire', 200)
MoreFire.addFireTime(entity, 'minecraft:soul_fire', 40)
MoreFire.clearFire(entity)
MoreFire.damage(entity, 'minecraft:soul_fire', 2.0)
```

## 事件

`MoreFireEvents.damage` 允许脚本修改或取消火焰伤害。一个受管理的火焰尝试替换实体身上的另一个受管理火焰时，会触发 `MoreFireEvents.fireReplace`。调用 `event.cancel()` 可以拒绝替换。

火焰方块或实体火焰被扑灭后会触发 `MoreFireEvents.fireExtinguish`。事件只读，`event.cause` 可能是 `water`、`rain`、`expired`、`manual`、`removed` 或 `replaced`；方块灭火时 `event.entity` 为 `null`：

```js
MoreFireEvents.fireExtinguish(event => {
  console.log(`${event.fireId} 被 ${event.cause} 扑灭`)
  // event.entity, event.level, event.pos
  // event.isEntityFire, event.isBlockFire
})
```
