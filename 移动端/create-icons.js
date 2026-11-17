const fs = require('fs');
const path = require('path');

const iconsDir = path.join(__dirname, 'src', 'static', 'icons');

const createSimplePng = (color, size = 48) => {
  const width = size;
  const height = size;
  
  const ihdr = Buffer.alloc(13);
  ihdr.writeUInt32BE(width, 0);
  ihdr.writeUInt32BE(height, 4);
  ihdr.writeUInt8(8, 8);
  ihdr.writeUInt8(6, 9);
  ihdr.writeUInt8(0, 10);
  ihdr.writeUInt8(0, 11);
  ihdr.writeUInt8(0, 12);
  
  const crc32Table = [];
  for (let n = 0; n < 256; n++) {
    let c = n;
    for (let k = 0; k < 8; k++) {
      c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1;
    }
    crc32Table[n] = c;
  }
  
  const crc32 = (buf) => {
    let crc = 0xffffffff;
    for (let i = 0; i < buf.length; i++) {
      crc = crc32Table[(crc ^ buf[i]) & 0xff] ^ (crc >>> 8);
    }
    return (crc ^ 0xffffffff) >>> 0;
  };
  
  const pngSignature = Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]);
  
  const createChunk = (type, data) => {
    const length = Buffer.alloc(4);
    length.writeUInt32BE(data.length, 0);
    const typeBuffer = Buffer.from(type);
    const crcData = Buffer.concat([typeBuffer, data]);
    const crcValue = crc32(crcData);
    const crcBuffer = Buffer.alloc(4);
    crcBuffer.writeUInt32BE(crcValue, 0);
    return Buffer.concat([length, typeBuffer, data, crcBuffer]);
  };
  
  const rawData = [];
  const r = parseInt(color.slice(1, 3), 16);
  const g = parseInt(color.slice(3, 5), 16);
  const b = parseInt(color.slice(5, 7), 16);
  
  const centerX = width / 2;
  const centerY = height / 2;
  const radius = Math.min(width, height) / 3;
  
  for (let y = 0; y < height; y++) {
    rawData.push(0);
    for (let x = 0; x < width; x++) {
      const dx = x - centerX;
      const dy = y - centerY;
      const distance = Math.sqrt(dx * dx + dy * dy);
      
      if (distance < radius) {
        rawData.push(r, g, b, 255);
      } else {
        rawData.push(0, 0, 0, 0);
      }
    }
  }
  
  const deflate = (data) => {
    const len = data.length;
    const result = [];
    result.push(0x78, 0x9c);
    
    let s1 = 1, s2 = 0;
    for (let i = 0; i < data.length; i++) {
      s1 = (s1 + data[i]) % 65521;
      s2 = (s2 + s1) % 65521;
    }
    
    const blocks = [];
    let pos = 0;
    while (pos < data.length) {
      const blockLen = Math.min(65535, data.length - pos);
      const isLast = pos + blockLen >= data.length;
      blocks.push(isLast ? 1 : 0);
      blocks.push(blockLen & 0xff);
      blocks.push((blockLen >> 8) & 0xff);
      blocks.push((~blockLen) & 0xff);
      blocks.push(((~blockLen) >> 8) & 0xff);
      for (let i = 0; i < blockLen; i++) {
        blocks.push(data[pos + i]);
      }
      pos += blockLen;
    }
    
    const adler32 = (s2 << 16) | s1;
    blocks.push((adler32 >> 24) & 0xff);
    blocks.push((adler32 >> 16) & 0xff);
    blocks.push((adler32 >> 8) & 0xff);
    blocks.push(adler32 & 0xff);
    
    return Buffer.from([...result, ...blocks]);
  };
  
  const compressed = deflate(Buffer.from(rawData));
  
  const ihdrChunk = createChunk('IHDR', ihdr);
  const idatChunk = createChunk('IDAT', compressed);
  const iendChunk = createChunk('IEND', Buffer.alloc(0));
  
  return Buffer.concat([pngSignature, ihdrChunk, idatChunk, iendChunk]);
};

const iconNames = ['home', 'match', 'circle', 'profile'];

iconNames.forEach(name => {
  const normalPng = createSimplePng('#4A5568');
  const activePng = createSimplePng('#1A365D');
  
  fs.writeFileSync(path.join(iconsDir, `${name}.png`), normalPng);
  fs.writeFileSync(path.join(iconsDir, `${name}-active.png`), activePng);
  
  console.log(`Created ${name}.png and ${name}-active.png`);
});

console.log('All icons created successfully!');
