import React, { useEffect, useState } from "react";
import axios from "axios";
import { useSearchParams } from "react-router";

export const WaitingPage = () => {
  const backendUrl = import.meta.env.VITE_BACKEND_URL;
  const [searchParams] = useSearchParams();
  const partyId = searchParams.get("partyId");
  const playerName = searchParams.get("playerName");

  const [players, setPlayers] = useState([]);

  const getParty = async () => {
    try {
      const res = await axios.get(`${backendUrl}/api/party/${partyId}`);
      setPlayers(res.data.players || []);
    } catch (err) {
      console.error("Error fetching party:", err);
    }
  };

  useEffect(() => {
    if (partyId) {
      getParty();
    }
  }, [partyId]);

  return (
    <div>
        <h1>PartyId: {partyId}</h1>
        <h2>Players</h2>
        {players.length > 0 ? (
            players.map((p, i) => <h3 key={i}>{p}</h3>)
        ) : (
            <li>No players yet...</li>
        )}
    </div>
  );
};
