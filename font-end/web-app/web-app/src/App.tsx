import { BrowserRouter, Routes, Route } from 'react-router-dom';
import MainLayout from './components/layout/MainLayout';
import PassengerPage from './pages/PassengerPage';
import OperatorDashboard from './pages/OperatorDashboard';
import MapMonitorPage from './pages/MapMonitorPage';
import './index.css';

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<MainLayout />}>
          <Route path="/" element={<PassengerPage />} />
          <Route path="/dashboard" element={<OperatorDashboard />} />
          <Route path="/map" element={<MapMonitorPage />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;
