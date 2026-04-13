const { get, post } = require('../../utils/request')

const GRID = 20
const CELL = 15 // px per cell

Page({
  data: {
    currentGame: 'snake',
    gameTitles: { snake: '🐍 贪吃蛇', tetris: '🧱 俄罗斯方块', pacman: '🟡 吃豆人' },
    score: 0,
    highScore: 0,
    isPlaying: false,
    isPaused: false,
    isGameOver: false,
    canvasW: GRID * CELL,
    canvasH: GRID * CELL,
    leaderboard: [],
    loadingLb: false,
    leaderboardGame: 'snake',
    currentUserId: ''
  },

  snake: [],
  food: { x: 0, y: 0 },
  dir: { x: 1, y: 0 },
  nextDir: { x: 1, y: 0 },
  loop: null,
  ctx: null,
  canvas: null,

  // --- tetris state ---
  tetrisBoard: [],
  tetrisPiece: null,
  tetrisNextPiece: null,
  tetrisCols: 10,
  tetrisRows: 20,
  tetrisCell: 15,
  tetrisShapes: [
    { shape: [[1,1,1,1]], color: '#00f5ff' },
    { shape: [[1,1],[1,1]], color: '#ffff00' },
    { shape: [[0,1,0],[1,1,1]], color: '#aa00ff' },
    { shape: [[1,0,0],[1,1,1]], color: '#ff6600' },
    { shape: [[0,0,1],[1,1,1]], color: '#0066ff' },
    { shape: [[1,1,0],[0,1,1]], color: '#ff0066' },
    { shape: [[0,1,1],[1,1,0]], color: '#00ff66' }
  ],

  onLoad() {
    this.setData({
      currentUserId: wx.getStorageSync('userId') || '',
      highScore: wx.getStorageSync('snakeHighScore') || 0
    })
  },

  onReady() {
    this.initCanvas()
    this.fetchLeaderboard()
  },

  onUnload() {
    if (this.loop) { clearInterval(this.loop); this.loop = null }
  },

  /* ── Canvas ── */
  initCanvas() {
    const query = wx.createSelectorQuery()
    query.select('#gameCanvas').fields({ node: true, size: true }).exec((res) => {
      if (!res[0]) return
      const canvas = res[0].node
      const ctx = canvas.getContext('2d')
      const dpr = wx.getWindowInfo().pixelRatio
      canvas.width = this.data.canvasW * dpr
      canvas.height = this.data.canvasH * dpr
      ctx.scale(dpr, dpr)
      this.canvas = canvas
      this.ctx = ctx
      this.resetSnake()
      this.drawSnake()
    })
  },

  /* ── Game selection ── */
  selectGame(e) {
    const game = e.currentTarget.dataset.game
    if (this.loop) { clearInterval(this.loop); this.loop = null }
    const hs = wx.getStorageSync(game + 'HighScore') || 0
    let canvasW, canvasH
    if (game === 'tetris') {
      canvasW = this.tetrisCols * this.tetrisCell
      canvasH = this.tetrisRows * this.tetrisCell
    } else {
      canvasW = GRID * CELL
      canvasH = GRID * CELL
    }
    this.setData({
      currentGame: game,
      score: 0, highScore: hs,
      isPlaying: false, isPaused: false, isGameOver: false,
      leaderboardGame: game,
      canvasW, canvasH
    })
    setTimeout(() => {
      this.initCanvas()
      this.fetchLeaderboard()
    }, 100)
  },

  /* ══════ SNAKE ══════ */
  resetSnake() {
    this.snake = [{ x: 10, y: 10 }]
    this.dir = { x: 1, y: 0 }
    this.nextDir = { x: 1, y: 0 }
    this.genFood()
  },

  genFood() {
    let f
    do {
      f = { x: Math.floor(Math.random() * (GRID - 2)) + 1, y: Math.floor(Math.random() * (GRID - 2)) + 1 }
    } while (this.snake.some(s => s.x === f.x && s.y === f.y))
    this.food = f
  },

  startGame() {
    if (this.data.currentGame === 'tetris') return this.startTetris()
    this.resetSnake()
    this.setData({ score: 0, isPlaying: true, isPaused: false, isGameOver: false })
    if (this.loop) clearInterval(this.loop)
    this.loop = setInterval(() => this.updateSnake(), 150)
  },

  pauseGame() {
    if (this.data.currentGame === 'tetris') return this.pauseTetris()
    if (this.data.isPaused) {
      this.setData({ isPaused: false })
      this.loop = setInterval(() => this.updateSnake(), 150)
    } else {
      this.setData({ isPaused: true })
      if (this.loop) { clearInterval(this.loop); this.loop = null }
    }
  },

  updateSnake() {
    if (!this.data.isPlaying || this.data.isPaused) return
    this.dir = { ...this.nextDir }
    const head = { x: this.snake[0].x + this.dir.x, y: this.snake[0].y + this.dir.y }
    if (head.x < 0 || head.x >= GRID || head.y < 0 || head.y >= GRID ||
        this.snake.some(s => s.x === head.x && s.y === head.y)) {
      return this.snakeGameOver()
    }
    this.snake.unshift(head)
    if (head.x === this.food.x && head.y === this.food.y) {
      const s = this.data.score + 10
      const hs = Math.max(s, this.data.highScore)
      this.setData({ score: s, highScore: hs })
      wx.setStorageSync('snakeHighScore', hs)
      this.genFood()
    } else {
      this.snake.pop()
    }
    this.drawSnake()
  },

  snakeGameOver() {
    this.setData({ isGameOver: true, isPlaying: false })
    if (this.loop) { clearInterval(this.loop); this.loop = null }
    this.submitScore('snake', this.data.score)
  },

  drawSnake() {
    const ctx = this.ctx
    if (!ctx) return
    const w = this.data.canvasW, h = this.data.canvasH
    ctx.fillStyle = '#1a1a2e'
    ctx.fillRect(0, 0, w, h)
    // grid
    ctx.strokeStyle = '#333'
    ctx.lineWidth = 0.5
    for (let i = 0; i <= GRID; i++) {
      ctx.beginPath(); ctx.moveTo(i * CELL, 0); ctx.lineTo(i * CELL, h); ctx.stroke()
      ctx.beginPath(); ctx.moveTo(0, i * CELL); ctx.lineTo(w, i * CELL); ctx.stroke()
    }
    // food
    ctx.fillStyle = '#4ade80'
    ctx.beginPath()
    ctx.arc(this.food.x * CELL + CELL / 2, this.food.y * CELL + CELL / 2, CELL / 2 - 2, 0, Math.PI * 2)
    ctx.fill()
    // snake
    this.snake.forEach((seg, i) => {
      const a = 1 - (i / this.snake.length) * 0.5
      ctx.fillStyle = i === 0 ? '#22c55e' : `rgba(34,197,94,${a})`
      ctx.fillRect(seg.x * CELL + 1, seg.y * CELL + 1, CELL - 2, CELL - 2)
    })
  },

  /* ══════ TETRIS ══════ */
  getRandomPiece() {
    const p = this.tetrisShapes[Math.floor(Math.random() * this.tetrisShapes.length)]
    return {
      shape: p.shape.map(r => [...r]),
      color: p.color,
      x: Math.floor((this.tetrisCols - p.shape[0].length) / 2),
      y: 0
    }
  },

  startTetris() {
    this.tetrisBoard = Array(this.tetrisRows).fill(null).map(() => new Array(this.tetrisCols).fill(0))
    this.tetrisPiece = this.getRandomPiece()
    this.tetrisNextPiece = this.getRandomPiece()
    this.setData({ score: 0, isPlaying: true, isPaused: false, isGameOver: false, highScore: wx.getStorageSync('tetrisHighScore') || 0 })
    if (this.loop) clearInterval(this.loop)
    this.loop = setInterval(() => this.updateTetris(), 500)
    this.drawTetris()
  },

  pauseTetris() {
    if (this.data.isPaused) {
      this.setData({ isPaused: false })
      this.loop = setInterval(() => this.updateTetris(), 500)
    } else {
      this.setData({ isPaused: true })
      if (this.loop) { clearInterval(this.loop); this.loop = null }
    }
  },

  updateTetris() {
    if (!this.data.isPlaying || this.data.isPaused || !this.tetrisPiece) return
    const ny = this.tetrisPiece.y + 1
    if (!this.tetrisCollision(this.tetrisPiece.shape, this.tetrisPiece.x, ny)) {
      this.tetrisPiece.y = ny
    } else {
      this.placeTetrisPiece()
      this.clearTetrisLines()
      this.tetrisPiece = this.tetrisNextPiece
      this.tetrisNextPiece = this.getRandomPiece()
      if (this.tetrisCollision(this.tetrisPiece.shape, this.tetrisPiece.x, this.tetrisPiece.y)) {
        this.setData({ isGameOver: true, isPlaying: false })
        if (this.loop) { clearInterval(this.loop); this.loop = null }
        this.submitScore('tetris', this.data.score)
        return
      }
    }
    this.drawTetris()
  },

  tetrisCollision(shape, ox, oy) {
    for (let y = 0; y < shape.length; y++) {
      for (let x = 0; x < shape[y].length; x++) {
        if (shape[y][x]) {
          const nx = ox + x, ny2 = oy + y
          if (nx < 0 || nx >= this.tetrisCols || ny2 >= this.tetrisRows) return true
          if (ny2 >= 0 && this.tetrisBoard[ny2][nx]) return true
        }
      }
    }
    return false
  },

  placeTetrisPiece() {
    const p = this.tetrisPiece
    for (let y = 0; y < p.shape.length; y++) {
      for (let x = 0; x < p.shape[y].length; x++) {
        if (p.shape[y][x]) {
          const by = p.y + y, bx = p.x + x
          if (by >= 0 && by < this.tetrisRows && bx >= 0 && bx < this.tetrisCols) {
            this.tetrisBoard[by][bx] = p.color
          }
        }
      }
    }
  },

  clearTetrisLines() {
    for (let y = this.tetrisRows - 1; y >= 0; y--) {
      if (this.tetrisBoard[y].every(c => c !== 0)) {
        this.tetrisBoard.splice(y, 1)
        this.tetrisBoard.unshift(new Array(this.tetrisCols).fill(0))
        const s = this.data.score + 100
        const hs = Math.max(s, this.data.highScore)
        this.setData({ score: s, highScore: hs })
        wx.setStorageSync('tetrisHighScore', hs)
      }
    }
  },

  rotatePiece() {
    if (!this.tetrisPiece) return
    const m = this.tetrisPiece.shape
    const rows = m.length, cols = m[0].length
    const rotated = []
    for (let x = 0; x < cols; x++) {
      const row = []
      for (let y = rows - 1; y >= 0; y--) row.push(m[y][x])
      rotated.push(row)
    }
    if (!this.tetrisCollision(rotated, this.tetrisPiece.x, this.tetrisPiece.y)) {
      this.tetrisPiece.shape = rotated
      this.drawTetris()
    }
  },

  drawTetris() {
    const ctx = this.ctx
    if (!ctx) return
    const C = this.tetrisCell, cols = this.tetrisCols, rows = this.tetrisRows
    ctx.fillStyle = '#0f0f23'
    ctx.fillRect(0, 0, cols * C, rows * C)
    // grid
    ctx.strokeStyle = '#1a1a3e'
    ctx.lineWidth = 0.5
    for (let i = 0; i <= cols; i++) {
      ctx.beginPath(); ctx.moveTo(i * C, 0); ctx.lineTo(i * C, rows * C); ctx.stroke()
    }
    for (let i = 0; i <= rows; i++) {
      ctx.beginPath(); ctx.moveTo(0, i * C); ctx.lineTo(cols * C, i * C); ctx.stroke()
    }
    // board
    for (let y = 0; y < rows; y++) {
      for (let x = 0; x < cols; x++) {
        if (this.tetrisBoard[y][x]) {
          ctx.fillStyle = this.tetrisBoard[y][x]
          ctx.fillRect(x * C + 1, y * C + 1, C - 2, C - 2)
        }
      }
    }
    // current piece
    if (this.tetrisPiece) {
      ctx.fillStyle = this.tetrisPiece.color
      for (let y = 0; y < this.tetrisPiece.shape.length; y++) {
        for (let x = 0; x < this.tetrisPiece.shape[y].length; x++) {
          if (this.tetrisPiece.shape[y][x]) {
            const dx = (this.tetrisPiece.x + x) * C
            const dy = (this.tetrisPiece.y + y) * C
            ctx.fillRect(dx + 1, dy + 1, C - 2, C - 2)
          }
        }
      }
    }
  },

  /* ══════ Direction pad ══════ */
  changeDir(e) {
    const d = e.currentTarget.dataset.dir
    const game = this.data.currentGame

    if (game === 'snake') {
      const map = { up: { x: 0, y: -1 }, down: { x: 0, y: 1 }, left: { x: -1, y: 0 }, right: { x: 1, y: 0 } }
      const nd = map[d]
      if (nd && (nd.x !== -this.dir.x || nd.y !== -this.dir.y)) {
        this.nextDir = nd
      }
    } else if (game === 'tetris') {
      if (!this.tetrisPiece || !this.data.isPlaying || this.data.isPaused) return
      if (d === 'left' && !this.tetrisCollision(this.tetrisPiece.shape, this.tetrisPiece.x - 1, this.tetrisPiece.y)) {
        this.tetrisPiece.x--
      } else if (d === 'right' && !this.tetrisCollision(this.tetrisPiece.shape, this.tetrisPiece.x + 1, this.tetrisPiece.y)) {
        this.tetrisPiece.x++
      } else if (d === 'down' && !this.tetrisCollision(this.tetrisPiece.shape, this.tetrisPiece.x, this.tetrisPiece.y + 1)) {
        this.tetrisPiece.y++
      } else if (d === 'up') {
        this.rotatePiece()
      }
      this.drawTetris()
    }
  },

  /* ── Leaderboard ── */
  switchLbTab(e) {
    this.setData({ leaderboardGame: e.currentTarget.dataset.game })
    this.fetchLeaderboard()
  },

  async fetchLeaderboard() {
    this.setData({ loadingLb: true })
    try {
      const res = await get(`/games/leaderboard/${this.data.leaderboardGame}`)
      this.setData({ leaderboard: (res.data || res || []).slice(0, 20) })
    } catch (err) { console.error('获取排行榜失败:', err) }
    this.setData({ loadingLb: false })
  },

  async submitScore(gameType, score) {
    if (score <= 0) return
    try {
      const userId = wx.getStorageSync('userId')
      const username = wx.getStorageSync('username') || '游客'
      await post(`/games/score?userId=${userId}&username=${encodeURIComponent(username)}&gameType=${gameType}&score=${score}`)
      this.fetchLeaderboard()
    } catch (err) { console.error('提交分数失败:', err) }
  },

  goBack() {
    wx.navigateBack({ fail: () => wx.switchTab({ url: '/pages/index/index' }) })
  }
})
