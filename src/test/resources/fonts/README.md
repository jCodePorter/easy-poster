# 测试字体资源

本目录包含 easy-poster 字体加载与回退链测试专用的两个 TrueType 测试字体：

- `EasyPosterTestSans.ttf`：家族名 `EasyPoster Test Sans`，细线几何字形
- `EasyPosterTestBlock.ttf`：家族名 `EasyPoster Test Block`，粗块几何字形

## 来源与生成方式

两个字体由本目录下的 `generate_test_fonts.py` 脚本使用 Python 标准库从零生成，不包含任何第三方商业字体数据。
字体覆盖基础 ASCII 可打印字符以及中文校验字符 `字体测试回退图表标题中文加载成功`，用于验证以下能力：

- `fontDir` 目录扫描、`.ttf` 加载与文件名/家族名别名索引
- 缺失字体名按 `fontFallback` 正确回退
- 不同字体文件产生可区分的字形像素
- 损坏字体文件跳过且不影响整体渲染
- 文本与图表共用字体解析链

重新生成命令：

```bash
python src/test/resources/fonts/generate_test_fonts.py
```

## 许可

采用 CC0 1.0 Universal 公有领域贡献声明，详见同目录 `LICENSE.txt`。
