# MoreFire 实现计划

## 目标

为 Minecraft 1.20.1 Forge 提供统一的 `BaseFireBlock` 火焰抽象，并通过可选 KubeJS 插件暴露火焰配置、实体着火状态、属性修饰器、火焰伤害事件和火焰替换事件。

## 约束

- 只修改 `E:\Server_mod\morefire`。
- 核心功能不依赖 KubeJS 或任何参考模组。
- 只自动管理 `BaseFireBlock` 子类；营火、火把、灯笼不纳入范围。
- KubeJS 为可选运行时集成，不打包 KubeJS。
- 包路径不包含 `example`。

## 设计

1. 将模板模组重命名为 `morefire`，主包使用 `com.morefire`。
2. 通过 `MoreFireRegistry` 在注册完成后扫描方块注册表，记录所有 `BaseFireBlock` 的 ID、默认火焰伤害和运行时配置。
3. 用 Mixin 统一接管 `BaseFireBlock` 的实体着火、雨水处理和水处理入口；通过实体扩展状态记录当前火焰 ID、着火总时长和已用时长。
4. 火焰方块不增加 `WATERLOGGED` 状态，也不把水写入火焰方块；`setBlockWaterExtinguish(false)` 时阻止水替换火焰，特殊火焰方块本身可以替换水方块完成点燃。
5. 用稳定 UUID 管理火焰专属 Attribute 修饰器；静态修饰器按火焰配置添加，动态修饰器服务端每 tick 按剩余着火时间更新，火焰结束或切换时清理。
6. 可选 KubeJS 插件通过 `kubejs.plugins.txt` 延迟加载，注册 `MoreFire` 绑定和 `MoreFireEvents` 事件组。KubeJS 不存在时核心仍可运行。
7. 添加兼容脚本，安全配置原版火焰、灵魂火、生灵火、末影火、远古火和铜绿火；脚本对未安装的模组跳过。

## KubeJS API

```js
MoreFire.get('minecraft:fire')
  .setEntityFireColor(0xFF6A00)
  .setAutoEntityFireColor(true)
  .setUseVanillaEntityFireAnimation(true)
  .setBlockRainExtinguish(true)
  .setBlockWaterExtinguish(false)
  .setEntityRainExtinguish(true)
  .setEntityWaterExtinguish(false)
  .setDamage(1.0)
  .addAttributeModifier({
    attribute: 'minecraft:generic.movement_speed',
    uuid: 'morefire:fire_slow',
    operation: 'multiply_total',
    amount: -0.1
  })
  .addDynamicAttributeModifier({
    attribute: 'minecraft:generic.attack_damage',
    uuid: 'morefire:fire_attack',
    operation: 'addition',
    amount: event => event.remainingFireTicks / 20.0
  })

MoreFire.getBurningFire(entity)
MoreFire.getFireTime(entity)
MoreFire.getFireTime(entity, 'minecraft:fire')
MoreFire.setFireTime(entity, 'minecraft:soul_fire', 200)
MoreFire.addFireTime(entity, 'minecraft:soul_fire', 40)
MoreFire.clearFire(entity)
MoreFire.damage(entity, 'minecraft:soul_fire', 2.0)

MoreFireEvents.damage(event => {})
MoreFireEvents.fireReplace(event => {})
```

`fireReplace` 在一种已管理火焰尝试替换另一种当前火焰时触发；同一火焰重复接触不触发。事件可取消替换，也可修改目标火焰和着火时间。

## 测试与验证

- 先添加不依赖 Minecraft 的失败测试，覆盖颜色、火焰配置、属性修饰器 UUID 和着火时间状态转换。
- 实现生产代码后运行单元测试。
- 运行 `gradlew build` 验证 Forge 映射、Mixin、资源处理和可选 KubeJS 编译依赖。
- 检查最终 JAR 不包含 KubeJS 类，并检查资源中存在插件描述文件和兼容脚本。
