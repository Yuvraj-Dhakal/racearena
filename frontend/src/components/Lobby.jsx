
import { useEffect, useState } from 'react'
import { getRoom, getRoomPlayers } from '../services/api'
import './Lobby.css'

function Lobby({ roomCode, username, isHost, onStartRace, onRaceStarted }) {
  const [players, setPlayers] = useState([])
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true

    const loadLobby = async () => {
      try {
        const [playerData, roomData] = await Promise.all([
          getRoomPlayers(roomCode),
          getRoom(roomCode),
        ])

        if (!active) return

        setPlayers(playerData)

        if (roomData.status === 'IN_PROGRESS') {
          onRaceStarted()
        }
      } catch (err) {
        if (active) setError(err.message)
      }
    }

    loadLobby()
    const interval = setInterval(loadLobby, 2000)

    return () => {
      active = false
      clearInterval(interval)
    }
  }, [roomCode, onRaceStarted])

  const copyRoomCode = async () => {
    try {
      await navigator.clipboard.writeText(roomCode)
    } catch {
      setError('Unable to copy room code.')
    }
  }

  return (
    <main className="lobby-page">
      <div className="lobby-card">
        <p className="lobby-tag">RACEARENA MULTIPLAYER</p>

        <h1>WAITING <span>LOBBY</span></h1>

        <p className="lobby-description">
          Invite your friends and get ready to race.
        </p>

        <div className="lobby-code">
          <span>ROOM CODE</span>
          <strong>{roomCode}</strong>
          <button onClick={copyRoomCode}>COPY CODE</button>
        </div>

        <div className="players-heading">
          <h2>RACERS</h2>
          <span>{players.length}/4 PLAYERS</span>
        </div>

        <div className="players-list">
          {players.map((item) => {
            const playerName = item.player?.username

            return (
              <div className="player-row" key={item.id}>
                <div className="player-avatar">🏎️</div>

                <span>{playerName || 'Racer'}</span>

                {playerName === username && (
                  <small>YOU</small>
                )}

                {playerName === username && isHost && (
                  <small>HOST</small>
                )}
              </div>
            )
          })}
        </div>

        {error && <p className="lobby-error">{error}</p>}

        {isHost ? (
          <button
            className="start-race-button"
            disabled={players.length < 2}
            onClick={onStartRace}
          >
            {players.length < 2
              ? 'WAITING FOR RACERS...'
              : 'START RACE'}
          </button>
        ) : (
          <p className="waiting-message">
            Waiting for the host to start the race...
          </p>
        )}
      </div>
    </main>
  )
}

export default Lobby
