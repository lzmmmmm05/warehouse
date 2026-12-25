// 归属：徐培博（公共基础模块）
/**
 * 构建产物一键部署到本机 Tomcat 9 的 warehouse 应用目录（单端口 8090）。
 *
 * 用法：
 *   cd frontend
 *   npm run deploy                    # = vite build + 本脚本
 *   TOMCAT_WEBAPP=D:/tomcat/webapps/warehouse npm run deploy   # 自定义目录
 *
 * 只覆盖 index.html 与 assets/，不动 WEB-INF（web.xml、classes、lib 由 Maven/Tomcat 维护）。
 */
import { cp, mkdir, rm, stat } from 'node:fs/promises'
import { existsSync } from 'node:fs'
import path from 'node:path'

const DIST = path.resolve('dist')
const TARGET = process.env.TOMCAT_WEBAPP || 'E:/dev/tomcat-9/webapps/warehouse'

async function main() {
  if (!existsSync(DIST)) {
    console.error('✗ 找不到 dist/，请先运行 npm run build')
    process.exit(1)
  }
  if (!existsSync(TARGET)) {
    console.error(`✗ 目标目录不存在：${TARGET}`)
    console.error('  1) 先把 war 部署到 Tomcat（copy target/warehouse-1.0-SNAPSHOT.war webapps/warehouse.war）')
    console.error('  2) 或用环境变量指定：TOMCAT_WEBAPP=<webapps/warehouse 绝对路径>')
    process.exit(1)
  }

  // 清掉旧的前端产物
  await rm(path.join(TARGET, 'assets'), { recursive: true, force: true })
  await rm(path.join(TARGET, 'index.html'), { force: true })

  await mkdir(TARGET, { recursive: true })
  await cp(DIST, TARGET, { recursive: true, force: true })

  const idx = await stat(path.join(TARGET, 'index.html'))
  console.log(`✓ 已部署到 ${TARGET}`)
  console.log(`  index.html ${idx.size} 字节`)
  console.log('  访问 http://localhost:8090/warehouse/')
}

main().catch((e) => {
  console.error('✗ 部署失败:', e.message)
  process.exit(1)
})