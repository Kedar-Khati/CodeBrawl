
import axios from 'axios'
import { useState } from 'react'
import { useNavigate } from 'react-router';

export const LandingPage = () => {
    const navigate = useNavigate();
    const [name,setName] = useState("");
    const [partyId,setPartyId] = useState("");
    const [toJoin,setToJoin] = useState("");
    const backendUrl = import.meta.env.VITE_BACKEND_URL;
    const handleCreateParty = async () =>{
        const data = (await axios.post(
            `${backendUrl}/api/party?hostName=${name}`,{})).data;
        console.log(data);
        setPartyId(data);
        navigate(`/wait?partyId=${data}&playerName=${name}`);
    }
    const handleJoinParty = async () =>{
        const data = (await axios.put(
            `${backendUrl}/api/party/${toJoin}?playerName=${name}`,{}));
        console.log(data.data);
        navigate(`/wait?partyId=${toJoin}&playerName=${name}`);
    }
    return (
        <>
        <h1>CodeBrawl</h1>
        <div>
            <h2>Player Name</h2>
            <input 
            value={name}
            placeholder='Type your name'
            onChange={(e) => {
                setName(e.target.value)
                console.log(name)}}></input>
            <h2>Create Party</h2>
            <button
            type='button'
            onClick={handleCreateParty}>Generate New PartyId</button>
            <h2>{partyId != "" ? `ID generated : ${partyId}`: ""}</h2>
            <h2>Join Party</h2>
            <input type='text'
            placeholder='Type PartyId to join'
            value={toJoin}
            onChange={(e) => setToJoin(e.target.value)}
            >
            </input>
            <button
            type='button'
            onClick={handleJoinParty}>Join Party</button>
        </div>
        </>
    )
}
