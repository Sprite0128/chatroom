<template>
  <div class="games-container">
    <div class="games-header">
      <el-button class="back-btn" @click="$router.push('/chat')" :icon="ArrowLeft" text>
        返回聊天室
      </el-button>
      <h1>🎮 游戏中心</h1>
    </div>

    <div class="games-grid">
      <div class="game-card snake-game" :class="{ active: currentGame === 'snake' }" @click="selectGame('snake')">
        <div class="game-icon">🐍</div>
        <h3>贪吃蛇</h3>
        <p>经典益智小游戏</p>
      </div>
      <div class="game-card tetris-game" :class="{ active: currentGame === 'tetris' }" @click="selectGame('tetris')">
        <div class="game-icon">🧱</div>
        <h3>俄罗斯方块</h3>
        <p>经典益智小游戏</p>
      </div>
      <div class="game-card pacman-game" :class="{ active: currentGame === 'pacman' }" @click="selectGame('pacman')">
        <div class="game-icon">🟡</div>
        <h3>吃豆人</h3>
        <p>经典街机小游戏</p>
      </div>
    </div>

    <div v-if="currentGame" class="game-area">
      <div v-if="currentGame === 'snake'" class="game-content">
        <div class="game-main">
          <div class="game-header">
            <h2>🐍 贪吃蛇</h2>
            <div class="game-stats">
              <span class="score">得分: {{ score }}</span>
              <span class="high-score">最高: {{ highScore }}</span>
            </div>
          </div>

          <div class="game-controls">
            <el-button @click="startGame" :disabled="isPlaying" type="primary">
              {{ isGameOver ? '重新开始' : '开始游戏' }}
            </el-button>
            <el-button @click="pauseGame" :disabled="!isPlaying || isPaused" type="warning">
              {{ isPaused ? '继续' : '暂停' }}
            </el-button>
          </div>

          <div class="canvas-wrapper">
            <canvas ref="gameCanvas" width="400" height="400"></canvas>
            <div v-if="isGameOver" class="game-over-overlay">
              <div class="game-over-content">
                <h2>游戏结束!</h2>
                <p>得分: {{ score }}</p>
                <el-button @click="startGame" type="primary">再来一局</el-button>
              </div>
            </div>
          </div>

          <div class="instructions">
            <p>使用 <kbd>↑</kbd> <kbd>↓</kbd> <kbd>←</kbd> <kbd>→</kbd> 或 <kbd>W</kbd> <kbd>A</kbd> <kbd>S</kbd> <kbd>D</kbd> 控制方向</p>
            <p><kbd>空格</kbd> 暂停/继续</p>
          </div>
        </div>
      </div>

      <div v-if="currentGame === 'tetris'" class="game-content">
        <div class="game-main">
          <div class="game-header">
            <h2>🧱 俄罗斯方块</h2>
            <div class="game-stats">
              <span class="score">得分: {{ tetrisScore }}</span>
              <span class="high-score">最高: {{ tetrisHighScore }}</span>
            </div>
          </div>

          <div class="game-controls">
            <el-button @click="startTetris" :disabled="tetrisPlaying" type="primary">
              {{ tetrisGameOver ? '重新开始' : '开始游戏' }}
            </el-button>
            <el-button @click="pauseTetris" :disabled="!tetrisPlaying || tetrisPaused" type="warning">
              {{ tetrisPaused ? '继续' : '暂停' }}
            </el-button>
          </div>

          <div class="canvas-wrapper">
            <canvas ref="tetrisCanvas" width="300" height="600"></canvas>
            <div v-if="tetrisGameOver" class="game-over-overlay">
              <div class="game-over-content">
                <h2>游戏结束!</h2>
                <p>得分: {{ tetrisScore }}</p>
                <el-button @click="startTetris" type="primary">再来一局</el-button>
              </div>
            </div>
          </div>

          <div class="instructions">
            <p>使用 <kbd>←</kbd> <kbd>→</kbd> 移动 | <kbd>↑</kbd> 旋转 | <kbd>↓</kbd> 加速下落 | <kbd>空格</kbd> 暂停</p>
          </div>
        </div>
      </div>

      <div v-if="currentGame === 'pacman'" class="game-content">
        <div class="game-main">
          <div class="game-header">
            <h2>🟡 吃豆人</h2>
            <div class="game-stats">
              <span class="score">得分: {{ pacmanScore }}</span>
              <span class="lives">生命: {{ pacmanLives }}</span>
            </div>
          </div>

          <div class="game-controls">
            <el-button @click="startPacman" :disabled="pacmanPlaying" type="primary">
              {{ pacmanGameOver ? '重新开始' : '开始游戏' }}
            </el-button>
            <el-button @click="pausePacman" :disabled="!pacmanPlaying || pacmanPaused" type="warning">
              {{ pacmanPaused ? '继续' : '暂停' }}
            </el-button>
          </div>

          <div class="canvas-wrapper">
            <canvas ref="pacmanCanvas" width="560" height="620"></canvas>
            <div v-if="pacmanGameOver" class="game-over-overlay">
              <div class="game-over-content">
                <h2>{{ pacmanWin ? '通关!' : '游戏结束!' }}</h2>
                <p>得分: {{ pacmanScore }}</p>
                <el-button @click="startPacman" type="primary">再来一局</el-button>
              </div>
            </div>
          </div>

          <div class="instructions">
            <p>使用 <kbd>↑</kbd> <kbd>↓</kbd> <kbd>←</kbd> <kbd>→</kbd> 或 <kbd>W</kbd> <kbd>A</kbd> <kbd>S</kbd> <kbd>D</kbd> 控制方向</p>
            <p>吃光所有豆子获胜！吃到能量豆可以反杀幽灵！</p>
          </div>
        </div>
      </div>

      <div class="leaderboard-panel">
        <div class="leaderboard-header">
          <h3>🏆 排行榜</h3>
          <el-button size="small" @click="fetchLeaderboard" :loading="loadingLeaderboard">
            刷新
          </el-button>
        </div>
        <div class="leaderboard-tabs">
          <button
            v-for="game in ['snake', 'tetris', 'pacman']"
            :key="game"
            :class="['tab-btn', { active: leaderboardGame === game }]"
            @click="leaderboardGame = game; fetchLeaderboard()"
          >
            {{ game === 'snake' ? '🐍 贪吃蛇' : game === 'tetris' ? '🧱 俄罗斯方块' : '🟡 吃豆人' }}
          </button>
        </div>
        <div class="leaderboard-list">
          <div v-if="loadingLeaderboard" class="loading">加载中...</div>
          <div v-else-if="leaderboard.length === 0" class="empty">暂无数据</div>
          <div v-else>
            <div
              v-for="(entry, index) in leaderboard"
              :key="entry.id"
              :class="['leaderboard-item', { 'current-user': entry.userId === currentUserId }]"
            >
              <span class="rank">{{ index + 1 }}</span>
              <span class="username">{{ entry.username }}</span>
              <span class="score">{{ entry.score }}分</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { ArrowLeft } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const currentGame = ref('snake')
const gameCanvas = ref(null)
const tetrisCanvas = ref(null)
const pacmanCanvas = ref(null)
const score = ref(0)
const highScore = ref(parseInt(localStorage.getItem('snakeHighScore') || '0'))
const isPlaying = ref(false)
const isPaused = ref(false)
const isGameOver = ref(false)
const leaderboard = ref([])
const loadingLeaderboard = ref(false)
const currentUserRank = ref(null)

const pacmanScore = ref(0)
const pacmanLives = ref(3)
const pacmanPlaying = ref(false)
const pacmanPaused = ref(false)
const pacmanGameOver = ref(false)
const pacmanWin = ref(false)
let pacmanCtx = null
let pacmanLoop = null
let pacman = null
let ghosts = []
let dots = []
let powerDots = []
let maze = []
let pacmanKeys = {}
let pacmanDirection = { x: 0, y: 0 }
let nextDirection = { x: 0, y: 0 }
const DOT_SIZE = 20
const MAZE_WIDTH = 28
const MAZE_HEIGHT = 31

const tetrisScore = ref(0)
const tetrisHighScore = ref(parseInt(localStorage.getItem('tetrisHighScore') || '0'))
const tetrisPlaying = ref(false)
const tetrisPaused = ref(false)
const tetrisGameOver = ref(false)

const currentUserId = parseInt(localStorage.getItem('userId') || '0')
const currentUsername = localStorage.getItem('username') || '游客'

let ctx = null
let tetrisCtx = null
let snake = []
let food = { x: 0, y: 0 }
let direction = { x: 0, y: 0 }
let gameLoop = null
let cellSize = 20
let gridSize = 20

let tetrisBoard = []
let tetrisCurrentPiece = null
let tetrisNextPiece = null
let tetrisLoop = null
let tetrisCellSize = 30
let tetrisCols = 10
let tetrisRows = 20
let tetrisSpeed = 500

const TETRIS_SHAPES = [
  { shape: [[1,1,1,1]], color: '#00f5ff' },
  { shape: [[1,1],[1,1]], color: '#ffff00' },
  { shape: [[0,1,0],[1,1,1]], color: '#aa00ff' },
  { shape: [[1,0,0],[1,1,1]], color: '#ff6600' },
  { shape: [[0,0,1],[1,1,1]], color: '#0066ff' },
  { shape: [[1,1,0],[0,1,1]], color: '#ff0066' },
  { shape: [[0,1,1],[1,1,0]], color: '#00ff66' }
]

const getRandomPiece = () => {
  const piece = TETRIS_SHAPES[Math.floor(Math.random() * TETRIS_SHAPES.length)]
  return {
    shape: piece.shape.map(row => [...row]),
    color: piece.color,
    x: Math.floor((tetrisCols - piece.shape[0].length) / 2),
    y: 0
  }
}

const leaderboardGame = ref('snake')

const fetchLeaderboard = async () => {
  loadingLeaderboard.value = true
  try {
    const { data } = await request.get(`/games/leaderboard/${leaderboardGame.value}`)
    leaderboard.value = data.data || []
    const userEntry = leaderboard.value.find(e => e.userId === currentUserId)
    currentUserRank.value = userEntry ? leaderboard.value.indexOf(userEntry) + 1 : null
  } catch (error) {
    console.error('获取排行榜失败:', error)
  } finally {
    loadingLeaderboard.value = false
  }
}

const selectGame = (game) => {
  currentGame.value = game
  if (game === 'snake') {
    nextTick(() => {
      initCanvas()
      fetchLeaderboard()
    })
  } else if (game === 'tetris') {
    nextTick(() => {
      initTetrisCanvas()
      fetchLeaderboard()
    })
  } else if (game === 'pacman') {
    nextTick(() => {
      initPacmanCanvas()
      fetchLeaderboard()
    })
  }
}

const initPacman = () => {
  maze = [
    [1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1],
    [1,0,0,0,0,0,0,0,0,0,0,0,0,0,1,1,0,0,0,0,0,0,0,0,0,0,0,1],
    [1,0,1,1,1,1,0,1,1,1,1,1,0,0,1,1,0,0,1,1,1,1,0,1,1,1,0,1],
    [1,0,1,1,1,1,0,1,1,1,1,1,0,0,1,1,0,0,1,1,1,1,0,1,1,1,0,1],
    [1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1],
    [1,0,1,1,1,1,0,1,1,0,1,1,1,1,1,1,1,1,1,0,1,1,0,1,1,1,0,1],
    [1,0,0,0,0,0,0,1,1,0,0,0,0,1,1,0,0,0,0,0,1,1,0,0,0,0,0,1],
    [1,1,1,1,1,1,0,1,1,1,1,1,0,1,1,0,1,1,1,1,1,0,1,1,1,1,1,1],
    [1,1,1,1,1,1,0,1,1,0,0,0,0,0,0,0,0,0,0,0,1,1,0,1,1,1,1,1],
    [1,1,1,1,1,1,0,1,1,0,1,1,1,0,0,1,1,1,0,0,1,1,0,1,1,1,1,1],
    [0,0,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0,1,0,0,0,0,0,0,0,0,0,0],
    [1,1,1,1,1,1,0,1,1,0,1,0,0,0,0,0,0,1,0,0,1,1,0,1,1,1,1,1],
    [1,1,1,1,1,1,0,1,1,0,1,1,1,1,1,1,1,1,0,0,1,1,0,1,1,1,1,1],
    [1,1,1,1,1,1,0,1,1,0,0,0,0,0,0,0,0,0,0,0,1,1,0,1,1,1,1,1],
    [1,0,0,0,0,0,0,0,0,0,0,0,0,0,1,1,0,0,0,0,0,0,0,0,0,0,0,1],
    [1,0,1,1,1,1,0,1,1,1,1,1,0,1,1,0,1,1,1,1,1,0,1,1,1,1,0,1],
    [1,0,0,0,1,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,1,0,0,1],
    [1,1,1,0,1,1,0,1,1,0,1,1,1,1,1,1,1,1,1,0,1,1,0,1,1,0,1,1],
    [1,0,0,0,0,0,0,1,1,0,0,0,0,1,1,0,0,0,0,0,1,1,0,0,0,0,0,1],
    [1,0,1,1,1,1,1,1,1,1,1,1,0,1,1,0,1,1,1,1,1,1,1,1,1,1,0,1],
    [1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1],
    [1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1]
  ]

  dots = []
  powerDots = []

  for (let y = 0; y < MAZE_HEIGHT; y++) {
    for (let x = 0; x < MAZE_WIDTH; x++) {
      if (maze[y][x] === 0) {
        const cx = x * DOT_SIZE + DOT_SIZE / 2
        const cy = y * DOT_SIZE + DOT_SIZE / 2
        if ((x === 1 && y === 1) || (x === 26 && y === 1) || (x === 1 && y === 20) || (x === 26 && y === 20)) {
          powerDots.push({ x: cx, y: cy, eaten: false })
        } else {
          dots.push({ x: cx, y: cy, eaten: false })
        }
      }
    }
  }

  pacman = {
    x: 14 * DOT_SIZE,
    y: 17 * DOT_SIZE,
    size: 18,
    direction: 0,
    nextDirection: 0,
    mouthOpen: 0,
    speed: 2
  }

  ghosts = [
    { x: 14 * DOT_SIZE, y: 10 * DOT_SIZE, color: '#ff0000', direction: 0, speed: 1.8, frightened: false, eaten: false },
    { x: 12 * DOT_SIZE, y: 14 * DOT_SIZE, color: '#ff00ff', direction: 0, speed: 1.9, frightened: false, eaten: false },
    { x: 14 * DOT_SIZE, y: 14 * DOT_SIZE, color: '#00ffff', direction: 0, speed: 1.9, frightened: false, eaten: false },
    { x: 16 * DOT_SIZE, y: 14 * DOT_SIZE, color: '#ffaa00', direction: 0, speed: 1.9, frightened: false, eaten: false }
  ]

  pacmanDirection = { x: 0, y: 0 }
  nextDirection = { x: 0, y: 0 }
}

const startPacman = () => {
  pacmanScore.value = 0
  pacmanLives.value = 3
  pacmanPlaying.value = true
  pacmanPaused.value = false
  pacmanGameOver.value = false
  pacmanWin.value = false
  initPacman()
  drawPacman()
  if (pacmanLoop) clearInterval(pacmanLoop)
  pacmanLoop = setInterval(updatePacman, 1000 / 60)
}

const pausePacman = () => {
  if (pacmanPaused.value) {
    pacmanPaused.value = false
    pacmanLoop = setInterval(updatePacman, 1000 / 60)
  } else {
    pacmanPaused.value = true
    if (pacmanLoop) {
      clearInterval(pacmanLoop)
      pacmanLoop = null
    }
  }
}

const updatePacman = () => {
  if (!pacmanPlaying.value || pacmanPaused.value || !pacman) return

  pacman.mouthOpen = (pacman.mouthOpen + 0.3) % (Math.PI * 2)

  const dirMap = {
    0: { x: 1, y: 0 },
    1: { x: 0, y: -1 },
    2: { x: -1, y: 0 },
    3: { x: 0, y: 1 }
  }

  const next = dirMap[pacman.nextDirection]
  const nextX = pacman.x + next.x * pacman.speed
  const nextY = pacman.y + next.y * pacman.speed
  const gridX = Math.floor((nextX + pacman.size / 2) / DOT_SIZE)
  const gridY = Math.floor((nextY + pacman.size / 2) / DOT_SIZE)

  if (gridX >= 0 && gridX < MAZE_WIDTH && gridY >= 0 && gridY < MAZE_HEIGHT && maze[gridY][gridX] !== 1) {
    pacman.direction = pacman.nextDirection
  }

  const curr = dirMap[pacman.direction]
  const newX = pacman.x + curr.x * pacman.speed
  const newGridX = Math.floor((newX + pacman.size / 2) / DOT_SIZE)
  const newGridY = Math.floor((pacman.y + pacman.size / 2) / DOT_SIZE)

  if (newGridX >= 0 && newGridX < MAZE_WIDTH && newGridY >= 0 && newGridY < MAZE_HEIGHT && maze[newGridY][newGridX] !== 1) {
    pacman.x = newX
  }

  if (pacman.x < 0) pacman.x = MAZE_WIDTH * DOT_SIZE - pacman.size
  if (pacman.x > MAZE_WIDTH * DOT_SIZE - pacman.size) pacman.x = 0

  dots.forEach(dot => {
    if (!dot.eaten) {
      const dist = Math.hypot(pacman.x + pacman.size / 2 - dot.x, pacman.y + pacman.size / 2 - dot.y)
      if (dist < pacman.size / 2 + 3) {
        dot.eaten = true
        pacmanScore.value += 10
      }
    }
  })

  powerDots.forEach(pd => {
    if (!pd.eaten) {
      const dist = Math.hypot(pacman.x + pacman.size / 2 - pd.x, pacman.y + pacman.size / 2 - pd.y)
      if (dist < pacman.size / 2 + 6) {
        pd.eaten = true
        pacmanScore.value += 50
        ghosts.forEach(g => {
          if (!g.eaten) {
            g.frightened = true
            setTimeout(() => { if (g) g.frightened = false }, 8000)
          }
        })
      }
    }
  })

  if (dots.every(d => d.eaten) && powerDots.every(p => p.eaten)) {
    pacmanWin.value = true
    pacmanGameOver.value = true
    pacmanPlaying.value = false
    if (pacmanLoop) {
      clearInterval(pacmanLoop)
      pacmanLoop = null
    }
    submitPacmanScore()
    return
  }

  ghosts.forEach(ghost => {
    if (ghost.eaten) {
      const homeX = 14 * DOT_SIZE
      const homeY = 10 * DOT_SIZE
      const dx = homeX - ghost.x
      const dy = homeY - ghost.y
      const dist = Math.hypot(dx, dy)
      if (dist > 5) {
        ghost.x += (dx / dist) * 4
        ghost.y += (dy / dist) * 4
      } else {
        ghost.eaten = false
      }
      return
    }

    if (ghost.frightened) {
      ghost.x += (Math.random() - 0.5) * ghost.speed * 2
      ghost.y += (Math.random() - 0.5) * ghost.speed * 2
    } else {
      const dx = pacman.x - ghost.x
      const dy = pacman.y - ghost.y
      if (Math.abs(dx) > Math.abs(dy)) {
        ghost.x += (dx > 0 ? 1 : -1) * ghost.speed
      } else {
        ghost.y += (dy > 0 ? 1 : -1) * ghost.speed
      }
    }

    const gGridX = Math.floor((ghost.x + 10) / DOT_SIZE)
    const gGridY = Math.floor((ghost.y + 10) / DOT_SIZE)

    if (gGridX >= 0 && gGridX < MAZE_WIDTH && gGridY >= 0 && gGridY < MAZE_HEIGHT) {
      if (maze[gGridY][gGridX] === 1) {
        ghost.x -= (Math.random() - 0.5) * 10
        ghost.y -= (Math.random() - 0.5) * 10
      }
    }

    const distToPac = Math.hypot(pacman.x - ghost.x, pacman.y - ghost.y)
    if (distToPac < pacman.size) {
      if (ghost.frightened) {
        ghost.eaten = true
        pacmanScore.value += 200
      } else {
        pacmanLives.value--
        if (pacmanLives.value <= 0) {
          pacmanGameOver.value = true
          pacmanPlaying.value = false
          if (pacmanLoop) {
            clearInterval(pacmanLoop)
            pacmanLoop = null
          }
          submitPacmanScore()
        } else {
          initPacman()
        }
      }
    }
  })

  drawPacman()
}

const drawPacman = () => {
  if (!pacmanCtx || !pacmanCanvas.value) return

  pacmanCtx.fillStyle = '#000'
  pacmanCtx.fillRect(0, 0, 560, 620)

  for (let y = 0; y < MAZE_HEIGHT; y++) {
    for (let x = 0; x < MAZE_WIDTH; x++) {
      if (maze[y][x] === 1) {
        pacmanCtx.fillStyle = '#2222ff'
        pacmanCtx.fillRect(x * DOT_SIZE, y * DOT_SIZE, DOT_SIZE, DOT_SIZE)
      }
    }
  }

  dots.forEach(dot => {
    if (!dot.eaten) {
      pacmanCtx.fillStyle = '#ffccaa'
      pacmanCtx.beginPath()
      pacmanCtx.arc(dot.x, dot.y, 3, 0, Math.PI * 2)
      pacmanCtx.fill()
    }
  })

  powerDots.forEach(pd => {
    if (!pd.eaten) {
      pacmanCtx.fillStyle = '#ffaaaa'
      pacmanCtx.beginPath()
      pacmanCtx.arc(pd.x, pd.y, 8, 0, Math.PI * 2)
      pacmanCtx.fill()
    }
  })

  ghosts.forEach(ghost => {
    pacmanCtx.fillStyle = ghost.frightened ? '#4444ff' : ghost.color
    pacmanCtx.beginPath()
    pacmanCtx.arc(ghost.x + 10, ghost.y + 10, 12, 0, Math.PI * 2)
    pacmanCtx.fill()

    pacmanCtx.fillStyle = ghost.frightened ? '#ffff00' : '#fff'
    pacmanCtx.beginPath()
    pacmanCtx.arc(ghost.x + 6, ghost.y + 7, 3, 0, Math.PI * 2)
    pacmanCtx.arc(ghost.x + 14, ghost.y + 7, 3, 0, Math.PI * 2)
    pacmanCtx.fill()

    pacmanCtx.fillStyle = '#000'
    pacmanCtx.beginPath()
    pacmanCtx.arc(ghost.x + 6, ghost.y + 7, 1.5, 0, Math.PI * 2)
    pacmanCtx.arc(ghost.x + 14, ghost.y + 7, 1.5, 0, Math.PI * 2)
    pacmanCtx.fill()
  })

  if (pacman) {
    pacmanCtx.fillStyle = '#ffff00'
    pacmanCtx.beginPath()
    const mouthAngle = Math.sin(pacman.mouthOpen) * 0.4
    const dir = pacman.direction
    const angles = { 0: -mouthAngle, 1: Math.PI / 2 - mouthAngle, 2: Math.PI + mouthAngle, 3: -Math.PI / 2 + mouthAngle }
    const startAngle = angles[dir] - Math.PI / 2
    const endAngle = angles[dir] + Math.PI / 2
    pacmanCtx.arc(pacman.x + pacman.size / 2, pacman.y + pacman.size / 2, pacman.size / 2, startAngle, endAngle)
    pacmanCtx.lineTo(pacman.x + pacman.size / 2, pacman.y + pacman.size / 2)
    pacmanCtx.fill()
  }
}

const initPacmanCanvas = () => {
  if (!pacmanCanvas.value) return
  pacmanCtx = pacmanCanvas.value.getContext('2d')
  initPacman()
  drawPacman()
}

const submitPacmanScore = async () => {
  if (pacmanScore.value <= 0) return
  try {
    await request.post('/games/score', null, {
      params: {
        userId: currentUserId,
        username: currentUsername,
        gameType: 'pacman',
        score: pacmanScore.value
      }
    })
    fetchLeaderboard()
  } catch (error) {
    console.error('提交分数失败:', error)
  }
}

const handlePacmanKeydown = (e) => {
  if (e.code === 'Space') {
    e.preventDefault()
    if (pacmanPlaying.value) {
      pausePacman()
    }
    return
  }

  if (!pacmanPlaying.value || pacmanPaused.value) return

  if (e.code === 'ArrowUp' || e.code === 'KeyW') {
    pacman.nextDirection = 1
  } else if (e.code === 'ArrowDown' || e.code === 'KeyS') {
    pacman.nextDirection = 3
  } else if (e.code === 'ArrowLeft' || e.code === 'KeyA') {
    pacman.nextDirection = 2
  } else if (e.code === 'ArrowRight' || e.code === 'KeyD') {
    pacman.nextDirection = 0
  }
}

const initCanvas = () => {
  if (!gameCanvas.value) return
  ctx = gameCanvas.value.getContext('2d')
  resetGame()
}

const initTetrisCanvas = () => {
  if (!tetrisCanvas.value) return
  tetrisCtx = tetrisCanvas.value.getContext('2d')
  tetrisBoard = Array(tetrisRows).fill(null).map(() => new Array(tetrisCols).fill(0))
  tetrisCurrentPiece = null
  drawTetrisBoard()
}

const resetGame = () => {
  snake = [{ x: 10, y: 10 }]
  direction = { x: 1, y: 0 }
  nextDirection = { x: 1, y: 0 }
  score.value = 0
  isPlaying.value = false
  isPaused.value = false
  isGameOver.value = false
  generateFood()
  draw()
}

const generateFood = () => {
  food = {
    x: Math.floor(Math.random() * (gridSize - 2)) + 1,
    y: Math.floor(Math.random() * (gridSize - 2)) + 1
  }
  if (snake.some(s => s.x === food.x && s.y === food.y)) {
    generateFood()
  }
}

const startGame = () => {
  resetGame()
  isPlaying.value = true
  isPaused.value = false
  isGameOver.value = false
  if (gameLoop) clearInterval(gameLoop)
  gameLoop = setInterval(update, 150)
}

const pauseGame = () => {
  if (isPaused.value) {
    isPaused.value = false
    gameLoop = setInterval(update, 150)
  } else {
    isPaused.value = true
    if (gameLoop) {
      clearInterval(gameLoop)
      gameLoop = null
    }
  }
}

const update = () => {
  if (!isPlaying.value || isPaused.value) return

  direction = { ...nextDirection }
  const head = { x: snake[0].x + direction.x, y: snake[0].y + direction.y }

  if (head.x < 0 || head.x >= gridSize || head.y < 0 || head.y >= gridSize) {
    gameOver()
    return
  }

  if (snake.some(s => s.x === head.x && s.y === head.y)) {
    gameOver()
    return
  }

  snake.unshift(head)

  if (head.x === food.x && head.y === food.y) {
    score.value += 10
    if (score.value > highScore.value) {
      highScore.value = score.value
      localStorage.setItem('snakeHighScore', highScore.value.toString())
    }
    generateFood()
  } else {
    snake.pop()
  }

  draw()
}

const gameOver = () => {
  isGameOver.value = true
  isPlaying.value = false
  if (gameLoop) {
    clearInterval(gameLoop)
    gameLoop = null
  }
  submitScore()
}

const draw = () => {
  if (!ctx || !gameCanvas.value) return

  ctx.fillStyle = '#1a1a2e'
  ctx.fillRect(0, 0, gameCanvas.value.width, gameCanvas.value.height)

  ctx.strokeStyle = '#333'
  ctx.lineWidth = 0.5
  for (let i = 0; i <= gridSize; i++) {
    ctx.beginPath()
    ctx.moveTo(i * cellSize, 0)
    ctx.lineTo(i * cellSize, gridSize * cellSize)
    ctx.stroke()
    ctx.beginPath()
    ctx.moveTo(0, i * cellSize)
    ctx.lineTo(gridSize * cellSize, i * cellSize)
    ctx.stroke()
  }

  ctx.fillStyle = '#4ade80'
  ctx.beginPath()
  ctx.arc(food.x * cellSize + cellSize / 2, food.y * cellSize + cellSize / 2, cellSize / 2 - 2, 0, Math.PI * 2)
  ctx.fill()

  snake.forEach((segment, index) => {
    const gradient = ctx.createLinearGradient(
      segment.x * cellSize, segment.y * cellSize,
      segment.x * cellSize + cellSize, segment.y * cellSize + cellSize
    )
    if (index === 0) {
      gradient.addColorStop(0, '#22c55e')
      gradient.addColorStop(1, '#16a34a')
    } else {
      const alpha = 1 - (index / snake.length) * 0.5
      gradient.addColorStop(0, `rgba(34, 197, 94, ${alpha})`)
      gradient.addColorStop(1, `rgba(22, 163, 74, ${alpha})`)
    }
    ctx.fillStyle = gradient
    ctx.beginPath()
    ctx.roundRect(
      segment.x * cellSize + 1,
      segment.y * cellSize + 1,
      cellSize - 2,
      cellSize - 2,
      4
    )
    ctx.fill()
  })
}

const handleKeydown = (e) => {
  if (e.code === 'Space') {
    e.preventDefault()
    if (isPlaying.value) {
      pauseGame()
    }
    return
  }

  if (!isPlaying.value || isPaused.value) return

  const keyMap = {
    'ArrowUp': { x: 0, y: -1 },
    'ArrowDown': { x: 0, y: 1 },
    'ArrowLeft': { x: -1, y: 0 },
    'ArrowRight': { x: 1, y: 0 },
    'KeyW': { x: 0, y: -1 },
    'KeyS': { x: 0, y: 1 },
    'KeyA': { x: -1, y: 0 },
    'KeyD': { x: 1, y: 0 }
  }

  const newDir = keyMap[e.code]
  if (newDir) {
    e.preventDefault()
    if (newDir.x !== -direction.x || newDir.y !== -direction.y) {
      nextDirection = newDir
    }
  }
}

const startTetris = () => {
  tetrisScore.value = 0
  tetrisPlaying.value = true
  tetrisPaused.value = false
  tetrisGameOver.value = false
  tetrisBoard = Array(tetrisRows).fill(null).map(() => new Array(tetrisCols).fill(0))
  tetrisCurrentPiece = getRandomPiece()
  tetrisNextPiece = getRandomPiece()
  if (tetrisLoop) clearInterval(tetrisLoop)
  tetrisLoop = setInterval(updateTetris, tetrisSpeed)
  drawTetrisBoard()
}

const pauseTetris = () => {
  if (tetrisPaused.value) {
    tetrisPaused.value = false
    tetrisLoop = setInterval(updateTetris, tetrisSpeed)
  } else {
    tetrisPaused.value = true
    if (tetrisLoop) {
      clearInterval(tetrisLoop)
      tetrisLoop = null
    }
  }
}

const updateTetris = () => {
  if (!tetrisPlaying.value || tetrisPaused.value || !tetrisCurrentPiece) return

  const newY = tetrisCurrentPiece.y + 1

  if (!checkCollision(tetrisCurrentPiece.shape, tetrisCurrentPiece.x, newY)) {
    tetrisCurrentPiece.y = newY
  } else {
    placePiece()
    clearLines()
    tetrisCurrentPiece = tetrisNextPiece
    tetrisNextPiece = getRandomPiece()

    if (checkCollision(tetrisCurrentPiece.shape, tetrisCurrentPiece.x, tetrisCurrentPiece.y)) {
      tetrisGameOver.value = true
      tetrisPlaying.value = false
      if (tetrisLoop) {
        clearInterval(tetrisLoop)
        tetrisLoop = null
      }
      submitTetrisScore()
    }
  }

  drawTetrisBoard()
}

const checkCollision = (shape, offsetX, offsetY) => {
  for (let y = 0; y < shape.length; y++) {
    for (let x = 0; x < shape[y].length; x++) {
      if (shape[y][x]) {
        const newX = offsetX + x
        const newY = offsetY + y
        if (newX < 0 || newX >= tetrisCols || newY >= tetrisRows) {
          return true
        }
        if (newY >= 0 && tetrisBoard[newY][newX]) {
          return true
        }
      }
    }
  }
  return false
}

const placePiece = () => {
  for (let y = 0; y < tetrisCurrentPiece.shape.length; y++) {
    for (let x = 0; x < tetrisCurrentPiece.shape[y].length; x++) {
      if (tetrisCurrentPiece.shape[y][x]) {
        const boardY = tetrisCurrentPiece.y + y
        const boardX = tetrisCurrentPiece.x + x
        if (boardY >= 0 && boardY < tetrisRows && boardX >= 0 && boardX < tetrisCols) {
          tetrisBoard[boardY][boardX] = tetrisCurrentPiece.color
        }
      }
    }
  }
}

const clearLines = () => {
  for (let y = tetrisRows - 1; y >= 0; y--) {
    if (tetrisBoard[y].every(cell => cell !== 0)) {
      tetrisBoard.splice(y, 1)
      tetrisBoard.unshift(new Array(tetrisCols).fill(0))
      tetrisScore.value += 100
      if (tetrisScore.value > tetrisHighScore.value) {
        tetrisHighScore.value = tetrisScore.value
        localStorage.setItem('tetrisHighScore', tetrisHighScore.value.toString())
      }
    }
  }
}

const rotateMatrix = (matrix) => {
  const rows = matrix.length
  const cols = matrix[0].length
  const rotated = []
  for (let x = 0; x < cols; x++) {
    const newRow = []
    for (let y = rows - 1; y >= 0; y--) {
      newRow.push(matrix[y][x])
    }
    rotated.push(newRow)
  }
  return rotated
}

const drawTetrisBoard = () => {
  if (!tetrisCtx || !tetrisCanvas.value) return

  tetrisCtx.fillStyle = '#0f0f23'
  tetrisCtx.fillRect(0, 0, tetrisCanvas.value.width, tetrisCanvas.value.height)

  tetrisCtx.strokeStyle = '#1a1a3e'
  tetrisCtx.lineWidth = 1
  for (let i = 0; i <= tetrisCols; i++) {
    tetrisCtx.beginPath()
    tetrisCtx.moveTo(i * tetrisCellSize, 0)
    tetrisCtx.lineTo(i * tetrisCellSize, tetrisRows * tetrisCellSize)
    tetrisCtx.stroke()
  }
  for (let i = 0; i <= tetrisRows; i++) {
    tetrisCtx.beginPath()
    tetrisCtx.moveTo(0, i * tetrisCellSize)
    tetrisCtx.lineTo(tetrisCols * tetrisCellSize, i * tetrisCellSize)
    tetrisCtx.stroke()
  }

  for (let y = 0; y < tetrisRows; y++) {
    for (let x = 0; x < tetrisCols; x++) {
      if (tetrisBoard[y][x]) {
        tetrisCtx.fillStyle = tetrisBoard[y][x]
        tetrisCtx.fillRect(
          x * tetrisCellSize + 2,
          y * tetrisCellSize + 2,
          tetrisCellSize - 4,
          tetrisCellSize - 4
        )
        tetrisCtx.fillStyle = 'rgba(255,255,255,0.3)'
        tetrisCtx.fillRect(
          x * tetrisCellSize + 2,
          y * tetrisCellSize + 2,
          tetrisCellSize - 4,
          4
        )
      }
    }
  }

  if (tetrisCurrentPiece) {
    tetrisCtx.fillStyle = tetrisCurrentPiece.color
    for (let y = 0; y < tetrisCurrentPiece.shape.length; y++) {
      for (let x = 0; x < tetrisCurrentPiece.shape[y].length; x++) {
        if (tetrisCurrentPiece.shape[y][x]) {
          const drawX = (tetrisCurrentPiece.x + x) * tetrisCellSize
          const drawY = (tetrisCurrentPiece.y + y) * tetrisCellSize
          tetrisCtx.fillRect(drawX + 2, drawY + 2, tetrisCellSize - 4, tetrisCellSize - 4)
          tetrisCtx.fillStyle = 'rgba(255,255,255,0.3)'
          tetrisCtx.fillRect(drawX + 2, drawY + 2, tetrisCellSize - 4, 4)
          tetrisCtx.fillStyle = tetrisCurrentPiece.color
        }
      }
    }
  }

  if (tetrisNextPiece) {
    tetrisCtx.fillStyle = 'rgba(255,255,255,0.5)'
    tetrisCtx.font = '14px Arial'
    tetrisCtx.fillText('Next:', tetrisCols * tetrisCellSize + 10, 30)
    for (let y = 0; y < tetrisNextPiece.shape.length; y++) {
      for (let x = 0; x < tetrisNextPiece.shape[y].length; x++) {
        if (tetrisNextPiece.shape[y][x]) {
          tetrisCtx.fillStyle = tetrisNextPiece.color
          tetrisCtx.fillRect(
            tetrisCols * tetrisCellSize + 10 + x * 25,
            50 + y * 25,
            23,
            23
          )
        }
      }
    }
  }

  tetrisCtx.fillStyle = '#fff'
  tetrisCtx.font = '16px Arial'
  tetrisCtx.fillText(`Score: ${tetrisScore.value}`, tetrisCols * tetrisCellSize + 10, 180)
  tetrisCtx.fillText(`High: ${tetrisHighScore.value}`, tetrisCols * tetrisCellSize + 10, 200)
}

const handleTetrisKeydown = (e) => {
  if (e.code === 'Space') {
    e.preventDefault()
    if (tetrisPlaying.value) {
      pauseTetris()
    }
    return
  }

  if (!tetrisPlaying.value || tetrisPaused.value || !tetrisCurrentPiece) return

  switch (e.code) {
    case 'ArrowLeft':
    case 'KeyA':
      if (!checkCollision(tetrisCurrentPiece.shape, tetrisCurrentPiece.x - 1, tetrisCurrentPiece.y)) {
        tetrisCurrentPiece.x--
      }
      break
    case 'ArrowRight':
    case 'KeyD':
      if (!checkCollision(tetrisCurrentPiece.shape, tetrisCurrentPiece.x + 1, tetrisCurrentPiece.y)) {
        tetrisCurrentPiece.x++
      }
      break
    case 'ArrowDown':
    case 'KeyS':
      if (!checkCollision(tetrisCurrentPiece.shape, tetrisCurrentPiece.x, tetrisCurrentPiece.y + 1)) {
        tetrisCurrentPiece.y++
      }
      break
    case 'ArrowUp':
    case 'KeyW':
      const rotated = rotateMatrix(tetrisCurrentPiece.shape)
      if (!checkCollision(rotated, tetrisCurrentPiece.x, tetrisCurrentPiece.y)) {
        tetrisCurrentPiece.shape = rotated
      }
      break
  }

  drawTetrisBoard()
}

const submitScore = async () => {
  if (score.value <= 0) return
  try {
    await request.post('/games/score', null, {
      params: {
        userId: currentUserId,
        username: currentUsername,
        gameType: 'snake',
        score: score.value
      }
    })
    fetchLeaderboard()
  } catch (error) {
    console.error('提交分数失败:', error)
  }
}

const submitTetrisScore = async () => {
  if (tetrisScore.value <= 0) return
  try {
    await request.post('/games/score', null, {
      params: {
        userId: currentUserId,
        username: currentUsername,
        gameType: 'tetris',
        score: tetrisScore.value
      }
    })
    fetchLeaderboard()
  } catch (error) {
    console.error('提交分数失败:', error)
  }
}

onMounted(() => {
  window.addEventListener('keydown', handleKeydown)
  window.addEventListener('keydown', handleTetrisKeydown)
  window.addEventListener('keydown', handlePacmanKeydown)
  fetchLeaderboard()
  nextTick(() => {
    initCanvas()
    initTetrisCanvas()
    initPacmanCanvas()
  })
})

onUnmounted(() => {
  window.removeEventListener('keydown', handleKeydown)
  window.removeEventListener('keydown', handleTetrisKeydown)
  window.removeEventListener('keydown', handlePacmanKeydown)
  if (gameLoop) {
    clearInterval(gameLoop)
  }
  if (tetrisLoop) {
    clearInterval(tetrisLoop)
  }
  if (pacmanLoop) {
    clearInterval(pacmanLoop)
  }
})
</script>

<style scoped lang="scss">
.games-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #0f0f23 0%, #1a1a2e 50%, #16213e 100%);
  padding: 20px;
  color: #fff;

  .games-header {
    display: flex;
    align-items: center;
    gap: 20px;
    margin-bottom: 30px;

    .back-btn {
      color: #a855f7;
    }

    h1 {
      margin: 0;
      font-size: 28px;
      background: linear-gradient(90deg, #a855f7, #ec4899);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }
  }

  .games-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 20px;
    margin-bottom: 30px;

    .game-card {
      background: rgba(255, 255, 255, 0.05);
      border: 1px solid rgba(255, 255, 255, 0.1);
      border-radius: 16px;
      padding: 24px;
      text-align: center;
      cursor: pointer;
      transition: all 0.3s ease;

      &:hover {
        transform: translateY(-4px);
        background: rgba(255, 255, 255, 0.1);
        border-color: rgba(168, 85, 247, 0.5);
      }

      &.active {
        border-color: #a855f7;
        background: rgba(168, 85, 247, 0.15);
      }

      .game-icon {
        font-size: 48px;
        margin-bottom: 12px;
      }

      h3 {
        margin: 0 0 8px 0;
        font-size: 18px;
        color: #fff;
      }

      p {
        margin: 0;
        font-size: 13px;
        color: rgba(255, 255, 255, 0.5);
      }
    }
  }

  .game-area {
    display: grid;
    grid-template-columns: 1fr 300px;
    gap: 24px;

    .game-content {
      background: rgba(255, 255, 255, 0.03);
      border: 1px solid rgba(255, 255, 255, 0.08);
      border-radius: 20px;
      padding: 24px;

      .game-main {
        .game-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 20px;

          h2 {
            margin: 0;
            font-size: 24px;
            color: #fff;
          }

          .game-stats {
            display: flex;
            gap: 20px;

            span {
              padding: 6px 14px;
              border-radius: 20px;
              font-size: 14px;

              &.score {
                background: rgba(168, 85, 247, 0.2);
                color: #a855f7;
              }

              &.high-score {
                background: rgba(236, 72, 153, 0.2);
                color: #ec4899;
              }

              &.combo {
                background: rgba(250, 204, 21, 0.2);
                color: #fbbf24;
              }

              &.level {
                background: rgba(34, 197, 94, 0.2);
                color: #4ade80;
              }

              &.rage {
                background: rgba(239, 68, 68, 0.3);
                color: #ef4444;
                animation: pulse 0.5s infinite alternate;
              }
            }
          }
        }

        .game-controls {
          display: flex;
          gap: 12px;
          margin-bottom: 20px;
        }

        .canvas-wrapper {
          position: relative;
          display: flex;
          justify-content: center;

          canvas {
            border-radius: 12px;
            background: #0a0a1a;
          }
        }

        .instructions {
          margin-top: 20px;
          text-align: center;

          p {
            color: rgba(255, 255, 255, 0.5);
            font-size: 13px;
            margin: 8px 0;

            kbd {
              background: rgba(255, 255, 255, 0.1);
              border: 1px solid rgba(255, 255, 255, 0.2);
              border-radius: 4px;
              padding: 2px 8px;
              margin: 0 4px;
              font-family: monospace;
            }
          }
        }
      }
    }

    .leaderboard-panel {
      background: rgba(255, 255, 255, 0.03);
      border: 1px solid rgba(255, 255, 255, 0.08);
      border-radius: 20px;
      padding: 20px;
      height: fit-content;

      .leaderboard-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 16px;

        h3 {
          margin: 0;
          font-size: 18px;
          color: #fbbf24;
        }
      }

      .leaderboard-tabs {
        display: flex;
        gap: 8px;
        margin-bottom: 16px;

        .tab-btn {
          flex: 1;
          padding: 8px;
          border: none;
          background: rgba(255, 255, 255, 0.05);
          color: rgba(255, 255, 255, 0.6);
          border-radius: 8px;
          cursor: pointer;
          font-size: 12px;
          transition: all 0.2s;

          &:hover {
            background: rgba(255, 255, 255, 0.1);
          }

          &.active {
            background: rgba(168, 85, 247, 0.3);
            color: #fff;
          }
        }
      }

      .leaderboard-list {
        .loading, .empty {
          text-align: center;
          color: rgba(255, 255, 255, 0.5);
          padding: 20px;
        }

        .leaderboard-item {
          display: flex;
          align-items: center;
          padding: 10px;
          border-radius: 8px;
          margin-bottom: 8px;
          background: rgba(255, 255, 255, 0.03);

          &.current-user {
            background: rgba(168, 85, 247, 0.2);
            border: 1px solid rgba(168, 85, 247, 0.3);
          }

          .rank {
            width: 28px;
            height: 28px;
            display: flex;
            align-items: center;
            justify-content: center;
            background: rgba(251, 191, 36, 0.2);
            color: #fbbf24;
            border-radius: 50%;
            font-weight: bold;
            font-size: 12px;
            margin-right: 12px;
          }

          .username {
            flex: 1;
            color: #fff;
            font-size: 14px;
          }

          .score {
            color: #a855f7;
            font-size: 14px;
            font-weight: bold;
          }
        }
      }
    }
  }

  .game-over-overlay {
    position: absolute;
    top: 0;
    left: 50%;
    transform: translateX(-50%);
    width: 400px;
    height: 400px;
    background: rgba(0, 0, 0, 0.85);
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 12px;

    .game-over-content {
      text-align: center;

      h2 {
        color: #ef4444;
        font-size: 36px;
        margin: 0 0 20px 0;
        text-shadow: 2px 2px 4px rgba(0,0,0,0.5);
      }

      p {
        color: #fff;
        font-size: 18px;
        margin: 0 0 20px 0;
      }
    }
  }
}

@keyframes pulse {
  from { opacity: 1; }
  to { opacity: 0.6; }
}

@media (max-width: 1024px) {
  .game-area {
    grid-template-columns: 1fr !important;

    .leaderboard-panel {
      order: -1;
    }
  }
}
</style>
