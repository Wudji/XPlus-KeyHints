# XPlus KeyHints

Minecraft 26.3 的 Fabric 客户端按键教程。首次进世界后自动显示，玩家完成或跳过后按 UUID 记录。回看入口位于「选项 → 控制 → 按键教程」。

## 安装

将构建得到的 JAR 放入实例的 `mods/`，并安装适配 Minecraft 26.3 的 Fabric API 和 Fabric Language Kotlin。安装 Mod Menu 后可以从模组详情打开按键调试页。

## 教程配置

首次启动会在 `config/xplus_keyhint/` 安装 `tutorial.json` 和中英文示例。编辑后重新打开教程即可读取配置。

- `developerId` 填写开发者的游戏内玩家名。匹配该名称时，每次进入世界都会自动打开教程。
- `pages` 的顺序决定分页顺序。每页用 `name` 或 `nameKey` 设置页名。
- `binding` 引用游戏中注册的动作 ID，例如 `key.jump`。教程读取该动作的当前按键。可以用 `name`、`description` 或其对应的语言键覆写文案。
- `keys` 填写固定按键，支持 `["K"]`、`["Ctrl", "K"]` 或 `["Ctrl+K"]`。若同一条目有 `binding`，`keys` 是与当前绑定一起显示的附加键。
- `lang/<语言代码>.json` 存放 `nameKey`、`descriptionKey` 和页名键对应的字符串。查找顺序是游戏当前语言、`defaultLanguage` 指定的语言、条目中的直接文案。
- `preview` 可填写 `media/` 目录内的相对文件名，例如 `shader.gif`，也可填写随模组打包的资源 ID。悬停键帽或说明卡片都能打开演示。

```json
{
  "developerId": "",
  "defaultLanguage": "en_us",
  "pages": [
    {
      "name": "基础控制",
      "hints": [
        {"binding": "key.jump", "name": "跳跃", "description": "跳上一格方块"},
        {"keys": ["Ctrl", "K"], "name": "切换光影", "descriptionKey": "shader.toggle", "preview": "shader.gif"}
      ]
    }
  ]
}
```

## 查找按键 ID

在 Mod Menu 打开 XPlus KeyHints，点击「开始监听」。返回世界触发快捷键，再打开调试页查看物理键 ID、组合键和匹配的注册动作 ID。点击记录可复制该行的按键或组合键 ID，将它作为 `keys` 数组中的一个字符串。点击「停止监听」结束采集。

## 按钮贴图

可用资源包覆盖所有 XPlus KeyHints 按钮的底图。将 PNG 和对应的 `.png.mcmeta` 放到资源包的 `assets/xplus_keyhints/textures/gui/sprites/widget/`。例如，`next.png`、`next_highlighted.png` 和 `next_disabled.png` 分别对应「下一页」的常态、悬停或键盘聚焦、禁用状态。默认贴图是 24 × 20 像素，使用 3 像素边框的九切片缩放。

| 文件名前缀 | 对应按钮 |
| --- | --- |
| `controls` | 原版控制菜单中的按键教程入口 |
| `skip` | 跳过教程 |
| `previous` | 上一页 |
| `next` | 下一页 |
| `finish` | 完成设置 |
| `debug_show` | 调试页的显示按键提示 |
| `debug_listen` | 调试页的开始监听和停止监听 |

可直接上传到 GitHub Wiki 的英文配置教程见 [Configuration](wiki/Configuration.md)。

## 开发

使用 Java 25。运行 `gradlew.bat build` 构建，运行 `gradlew.bat runClient` 启动开发客户端。键帽 SVG 源稿位于 `art/`，Minecraft 渲染用 PNG 位于模组资源中。
