import './App.css'
import { BrowserRouter, Routes, Route } from "react-router";
import { LandingPage } from './pages/LandingPage';
import { WaitingPage } from './pages/WaitingPage';

function App() {

  return (
    <>
    <BrowserRouter>
      <Routes>
        <Route path='/' element={<LandingPage/>}/>
        <Route path='/wait' element={<WaitingPage/>}></Route>
      </Routes>
    </BrowserRouter>
    </>
  )
}

export default App
