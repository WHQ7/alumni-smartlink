/**
 * App 图标生成脚本
 *
 * 使用方法：
 * 1. 准备一张 1024x1024 的 PNG 图标，命名为 logo.png 放在此目录
 * 2. 运行: node generate-icons.js
 *
 * 依赖安装: npm install jimp
 */

const Jimp = require('jimp');
const path = require('path');
const fs = require('fs');

const sizes = [
  { name: 'icon-20.png', size: 20 },
  { name: 'icon-29.png', size: 29 },
  { name: 'icon-40.png', size: 40 },
  { name: 'icon-58.png', size: 58 },
  { name: 'icon-60.png', size: 60 },
  { name: 'icon-72.png', size: 72 },
  { name: 'icon-76.png', size: 76 },
  { name: 'icon-80.png', size: 80 },
  { name: 'icon-87.png', size: 87 },
  { name: 'icon-96.png', size: 96 },
  { name: 'icon-120.png', size: 120 },
  { name: 'icon-144.png', size: 144 },
  { name: 'icon-152.png', size: 152 },
  { name: 'icon-167.png', size: 167 },
  { name: 'icon-180.png', size: 180 },
  { name: 'icon-192.png', size: 192 },
  { name: 'icon-1024.png', size: 1024 }
];

async function generateIcons() {
  const sourcePath = path.join(__dirname, 'logo.png');
  const outputDir = path.join(__dirname, 'src', 'static', 'icons');

  // 确保输出目录存在
  if (!fs.existsSync(outputDir)) {
    fs.mkdirSync(outputDir, { recursive: true });
  }

  // 检查源文件
  if (!fs.existsSync(sourcePath)) {
    console.log('❌ 请将 logo.png 文件放在脚本同目录下');
    console.log('   要求: 1024x1024 像素的 PNG 图片');
    return;
  }

  console.log('🚀 开始生成图标...');

  try {
    const image = await Jimp.read(sourcePath);

    for (const item of sizes) {
      const outputPath = path.join(outputDir, item.name);
      await image.clone()
        .resize(item.size, item.size)
        .writeAsync(outputPath);
      console.log(`✅ 已生成: ${item.name} (${item.size}x${item.size})`);
    }

    console.log('\n🎉 所有图标生成完成！');
    console.log(`📁 输出目录: ${outputDir}`);
  } catch (err) {
    console.error('❌ 生成失败:', err.message);
  }
}

generateIcons();
