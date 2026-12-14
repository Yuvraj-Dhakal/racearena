
import { useEffect, useRef, useState } from 'react'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import './RaceGame.css'

function RaceGame({ roomCode, username, playerId }) {
  const canvasRef = useRef(null)
  const keysRef = useRef({})
  const positionRef = useRef({
    x: 400,
    y: 500,
    angle: -Math.PI / 2,
    speed: 0,
  })
  const playersRef = useRef({})
  const clientRef = useRef(null)

  const [countdown, setCountdown] = useState(3)
  const [speed, setSpeed] = useState(0)
  const [connected, setConnected] = useState(false)

  useEffect(() => {
    const client = new Client({
      webSocketFactory: () => new SockJS('http://localhost:8080/ws'),
      reconnectDelay: 3000,
      onConnect: () => {
        setConnected(true)

        client.subscribe(`/topic/race/${roomCode}`, (message) => {
          const update = JSON.parse(message.body)
          playersRef.current[update.playerId] = update
        })
      },
      onDisconnect: () => setConnected(false),
      onStompError: () => setConnected(false),
    })

    clientRef.current = client
    client.activate()

    return () => {
      client.deactivate()
    }
  }, [roomCode])

  useEffect(() => {
    const down = (event) => {
      if (['ArrowUp', 'ArrowDown', 'ArrowLeft', 'ArrowRight', ' '].includes(event.key)) {
        event.preventDefault()
      }
      keysRef.current[event.key.toLowerCase()] = true
    }

    const up = (event) => {
      keysRef.current[event.key.toLowerCase()] = false
    }

    window.addEventListener('keydown', down)
    window.addEventListener('keyup', up)

    return () => {
      window.removeEventListener('keydown', down)
      window.removeEventListener('keyup', up)
    }
  }, [])

  useEffect(() => {
    const timer = setInterval(() => {
      setCountdown((value) => {
        if (value <= 1) {
          clearInterval(timer)
          return 0
        }
        return value - 1
      })
    }, 1000)

    return () => clearInterval(timer)
  }, [])

  useEffect(() => {
    let animationFrame
    let lastSpeedUpdate = 0

    const draw = (timestamp) => {
      const canvas = canvasRef.current
      if (!canvas) return

      const ctx = canvas.getContext('2d')
      const position = positionRef.current
      const keys = keysRef.current

      if (countdown === 0) {
        if (keys.arrowup || keys.w) {
          position.speed = Math.min(position.speed + 0.12, 5)
        } else {
          position.speed = Math.max(position.speed - 0.05, 0)
        }

        if (keys.arrowdown || keys.s) {
          position.speed = Math.max(position.speed - 0.12, -2)
        }

        if (keys.arrowleft || keys.a) position.angle -= 0.045
        if (keys.arrowright || keys.d) position.angle += 0.045

        position.x += Math.cos(position.angle) * position.speed
        position.y += Math.sin(position.angle) * position.speed

        position.x = Math.max(35, Math.min(765, position.x))
        position.y = Math.max(35, Math.min(565, position.y))

        if (timestamp - lastSpeedUpdate > 100) {
          setSpeed(Math.round(Math.abs(position.speed) * 20))
          lastSpeedUpdate = timestamp
        }
      }

      ctx.clearRect(0, 0, canvas.width, canvas.height)

      ctx.fillStyle = '#176b3a'
      ctx.fillRect(0, 0, 800, 600)

      ctx.fillStyle = '#343a40'
      ctx.fillRect(70, 40, 660, 520)

      ctx.strokeStyle = '#ffffff'
      ctx.lineWidth = 5
      ctx.setLineDash([25, 20])
      ctx.strokeRect(100, 70, 600, 460)
      ctx.setLineDash([])

      ctx.strokeStyle = '#f5a623'
      ctx.lineWidth = 3
      ctx.strokeRect(145, 115, 510, 370)

      ctx.fillStyle = '#ffffff'
      ctx.font = 'bold 17px Arial'
      ctx.textAlign = 'center'
      ctx.fillText('RACEARENA', 400, 300)

      ctx.save()
      ctx.translate(position.x, position.y)
      ctx.rotate(position.angle)
      ctx.fillStyle = '#ff3b3b'
      ctx.fillRect(-18, -10, 36, 20)
      ctx.fillStyle = '#111827'
      ctx.fillRect(-5, -8, 13, 16)
      ctx.fillStyle = '#ffffff'
      ctx.fillRect(10, -7, 5, 4)
      ctx.fillRect(10, 3, 5, 4)
      ctx.restore()

      Object.values(playersRef.current).forEach((player) => {
        if (String(player.playerId) === String(playerId)) return

        ctx.save()
        ctx.translate(player.x, player.y)
        ctx.rotate(player.angle)
        ctx.fillStyle = '#3b82f6'
        ctx.fillRect(-18, -10, 36, 20)
        ctx.fillStyle = '#111827'
        ctx.fillRect(-5, -8, 13, 16)
        ctx.restore()
      })

      if (countdown > 0) {
        ctx.fillStyle = 'rgba(0,0,0,0.6)'
        ctx.fillRect(0, 0, 800, 600)
        ctx.fillStyle = '#ffffff'
        ctx.font = 'bold 100px Arial'
        ctx.textAlign = 'center'
        ctx.fillText(countdown, 400, 330)
      } else {
        ctx.fillStyle = '#f5a623'
        ctx.font = 'bold 25px Arial'
        ctx.textAlign = 'center'
        ctx.fillText('GO!', 400, 30)
      }

      if (clientRef.current?.connected && countdown === 0) {
        clientRef.current.publish({
          destination: `/app/race/${roomCode}/position`,
          body: JSON.stringify({
            playerId: Number(playerId),
            x: position.x,
            y: position.y,
            angle: position.angle,
            speed: position.speed,
          }),
        })
      }

      animationFrame = requestAnimationFrame(draw)
    }

    draw()

    return () => cancelAnimationFrame(animationFrame)
  }, [countdown, roomCode, playerId])

  const holdControl = (key) => ({
    onPointerDown: (event) => {
      event.preventDefault()
      keysRef.current[key] = true
    },
    onPointerUp: () => {
      keysRef.current[key] = false
    },
    onPointerLeave: () => {
      keysRef.current[key] = false
    },
    onPointerCancel: () => {
      keysRef.current[key] = false
    },
  })

  return (
    <main className="race-game">
      <header className="race-header">
        <h1>RACE<span>ARENA</span></h1>
        <div>ROOM: {roomCode}</div>
        <div>{connected ? '● CONNECTED' : '● CONNECTING...'}</div>
      </header>

      <section className="race-info">
        <div>
          <small>RACER</small>
          <strong>{username}</strong>
        </div>
        <div>
          <small>SPEED</small>
          <strong>{speed} KM/H</strong>
        </div>
        <div>
          <small>STATUS</small>
          <strong>{countdown > 0 ? 'GET READY' : 'RACING'}</strong>
        </div>
      </section>

      <canvas
        ref={canvasRef}
        width={800}
        height={600}
        className="race-canvas"
      />

      <section className="touch-controls">
        <div className="steering-controls">
          <button {...holdControl('arrowleft')}>◀</button>
          <button {...holdControl('arrowright')}>▶</button>
        </div>

        <div className="driving-controls">
          <button {...holdControl('arrowup')}>ACCELERATE</button>
          <button {...holdControl('arrowdown')}>BRAKE</button>
        </div>
      </section>

      <p className="race-controls">
        CONTROLS: W / ↑ ACCELERATE · S / ↓ BRAKE · A / ← LEFT · D / → RIGHT
      </p>
    </main>
  )
}

export default RaceGame
