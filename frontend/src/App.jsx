
import { useState, useCallback } from 'react'
import {
  registerPlayer,
  createRoom,
  joinRoom,
  startRace,
} from './services/api'
import Lobby from './components/Lobby'
import RaceGame from './components/RaceGame'
import './App.css'

function App() {
  const [username, setUsername] = useState('')
  const [roomCode, setRoomCode] = useState('')
  const [activeRoomCode, setActiveRoomCode] = useState('')
  const [playerId, setPlayerId] = useState(null)
  const [isHost, setIsHost] = useState(false)
  const [raceStarted, setRaceStarted] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const handleCreateRoom = async () => {
    const name = username.trim()

    if (!name) {
      setError('Please enter your racer name.')
      return
    }

    setLoading(true)
    setError('')

    try {
      const player = await registerPlayer(name)
      const room = await createRoom(name)

      await joinRoom(room.roomCode, player.id)

      setPlayerId(player.id)
      setIsHost(true)
      setActiveRoomCode(room.roomCode)
    } catch (err) {
      setError(err.message || 'Unable to create room.')
    } finally {
      setLoading(false)
    }
  }

  const handleJoinRoom = async () => {
    const name = username.trim()
    const code = roomCode.trim().toUpperCase()

    if (!name || !code) {
      setError('Enter your racer name and room code.')
      return
    }

    if (code.length !== 6) {
      setError('Room code must contain 6 characters.')
      return
    }

    setLoading(true)
    setError('')

    try {
      const player = await registerPlayer(name)
      await joinRoom(code, player.id)

      setPlayerId(player.id)
      setIsHost(false)
      setActiveRoomCode(code)
    } catch (err) {
      setError(err.message || 'Unable to join room.')
    } finally {
      setLoading(false)
    }
  }

  const handleStartRace = async () => {
    setError('')

    try {
      await startRace(activeRoomCode, username.trim())
      setRaceStarted(true)
    } catch (err) {
      setError(err.message || 'Unable to start race.')
    }
  }

  const handleRaceStarted = useCallback(() => {
    setRaceStarted(true)
  }, [])

  if (raceStarted) {
    return (
      <RaceGame
        roomCode={activeRoomCode}
        username={username.trim()}
        playerId={playerId}
      />
    )
  }

  if (activeRoomCode) {
    return (
      <>
        <Lobby
          roomCode={activeRoomCode}
          username={username.trim()}
          isHost={isHost}
          onStartRace={handleStartRace}
          onRaceStarted={handleRaceStarted}
        />
        {error && <p className="message error">{error}</p>}
      </>
    )
  }

  return (
    <div className="app">
      <nav className="navbar">
        <h2>RACE<span>ARENA</span></h2>
        <div className="online">● Multiplayer Arena</div>
      </nav>

      <main className="hero">
        <section className="hero-content">
          <p className="tag">REAL-TIME MULTIPLAYER RACING</p>

          <h1>
            RACE WITH<br />
            <span>YOUR FRIENDS.</span>
          </h1>

          <p className="description">
            Challenge your friends, compete in real-time and
            become the ultimate racing champion.
          </p>

          <div className="panel">
            <label>YOUR RACER NAME</label>

            <input
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="Enter your username"
              maxLength={20}
              disabled={loading}
            />

            <div className="race-actions">
              <div className="action-card">
                <div className="action-icon">🏁</div>
                <h3>Create a race</h3>
                <p>Start a new room and invite your friends.</p>

                <button onClick={handleCreateRoom} disabled={loading}>
                  {loading ? 'PLEASE WAIT...' : 'CREATE ROOM'}
                </button>
              </div>

              <div className="action-card">
                <div className="action-icon">🚦</div>
                <h3>Join a race</h3>
                <p>Enter a room code to join your friends.</p>

                <input
                  className="room-input"
                  value={roomCode}
                  onChange={(e) =>
                    setRoomCode(e.target.value.toUpperCase())
                  }
                  placeholder="ROOM CODE"
                  maxLength={6}
                  disabled={loading}
                />

                <button
                  className="secondary-button"
                  onClick={handleJoinRoom}
                  disabled={loading}
                >
                  {loading ? 'JOINING...' : 'JOIN RACE'}
                </button>
              </div>
            </div>

            {error && <p className="message error">{error}</p>}
          </div>
        </section>

        <section className="race-art">
          <div className="track">
            <div className="car red">🏎️</div>
            <div className="car blue">🏎️</div>
            <div className="track-label">READY. SET. RACE.</div>
          </div>
        </section>
      </main>

      <footer>RACEARENA — BUILT FOR COMPETITION</footer>
    </div>
  )
}

export default App
