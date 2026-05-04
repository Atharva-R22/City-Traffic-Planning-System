import { useState, useEffect } from 'react';
import axios from 'axios';
import { MapContainer, TileLayer, CircleMarker, Popup, Tooltip } from 'react-leaflet';
import { MapPin, Activity, AlertTriangle, ShieldAlert } from 'lucide-react';

const API_BASE_URL = 'http://localhost:8082/api';

// New York default center
const MAP_CENTER = [40.7128, -73.9352];
const MAP_ZOOM = 11;

const LiveMap = () => {
  const [locations, setLocations] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const fetchTrafficData = async () => {
    try {
      const response = await axios.get(`${API_BASE_URL}/dashboard/realtime`);
      if (response.data && response.data.trafficSnapshot) {
        setLocations(response.data.trafficSnapshot);
      }
      setLoading(false);
    } catch (err) {
      console.error('Error fetching realtime map data:', err);
      setError('Failed to fetch map data');
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchTrafficData();
    const intervalId = setInterval(fetchTrafficData, 5000);
    return () => clearInterval(intervalId);
  }, []);

  if (loading && locations.length === 0) {
    return (
      <div className="h-full flex items-center justify-center">
        <div className="w-12 h-12 border-4 border-blue-500/30 border-t-blue-500 rounded-full animate-spin"></div>
      </div>
    );
  }

  const getMarkerOptions = (status) => {
    switch (status) {
      case 'CRITICAL':
        return { color: '#ef4444', fillColor: '#ef4444', icon: ShieldAlert, pulseClass: 'animate-ping' };
      case 'HIGH':
        return { color: '#f59e0b', fillColor: '#f59e0b', icon: AlertTriangle, pulseClass: 'animate-pulse' };
      case 'MEDIUM':
        return { color: '#eab308', fillColor: '#eab308', icon: Activity, pulseClass: '' };
      case 'NORMAL':
      default:
        return { color: '#10b981', fillColor: '#10b981', icon: MapPin, pulseClass: '' };
    }
  };

  return (
    <div className="flex flex-col h-full animate-fade-in pb-8">
      {/* Header */}
      <div className="flex justify-between items-end mb-6">
        <div>
          <h1 className="text-3xl font-bold text-white mb-2 tracking-tight">Live Intelligence Map</h1>
          <p className="text-slate-400">Real-time geospatial traffic tracking</p>
        </div>
        <div className="glass-card px-4 py-2 flex items-center space-x-3">
          <div className="flex items-center space-x-1"><div className="w-3 h-3 rounded-full bg-emerald-500"></div><span className="text-xs text-slate-300">Normal</span></div>
          <div className="flex items-center space-x-1"><div className="w-3 h-3 rounded-full bg-yellow-500"></div><span className="text-xs text-slate-300">Medium</span></div>
          <div className="flex items-center space-x-1"><div className="w-3 h-3 rounded-full bg-amber-500"></div><span className="text-xs text-slate-300">High</span></div>
          <div className="flex items-center space-x-1"><div className="w-3 h-3 rounded-full bg-red-500 animate-pulse"></div><span className="text-xs text-slate-300">Critical</span></div>
        </div>
      </div>

      {/* Map Container */}
      <div className="flex-1 glass-panel overflow-hidden relative shadow-2xl shadow-blue-900/20 border border-slate-700/50 rounded-2xl">
        {error && (
          <div className="absolute inset-0 z-[1000] bg-slate-900/80 backdrop-blur flex flex-col items-center justify-center text-red-400">
            <AlertTriangle size={48} className="mb-4 opacity-80" />
            <h3 className="text-xl font-bold text-white">Map Initialization Failed</h3>
            <p>{error}</p>
          </div>
        )}
        
        <MapContainer 
          center={MAP_CENTER} 
          zoom={MAP_ZOOM} 
          style={{ height: '100%', width: '100%', background: '#0f172a' }}
          zoomControl={false}
        >
          {/* Dark themed map tiles (CartoDB Dark Matter) */}
          <TileLayer
            url="https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png"
            attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors &copy; <a href="https://carto.com/attributions">CARTO</a>'
          />

          {locations.map((loc) => {
            const options = getMarkerOptions(loc.status);
            const StatusIcon = options.icon;
            
            return (
              <CircleMarker
                key={loc.id}
                center={[loc.latitude, loc.longitude]}
                radius={12}
                pathOptions={{
                  color: options.color,
                  fillColor: options.fillColor,
                  fillOpacity: 0.6,
                  weight: 2
                }}
              >
                <Tooltip direction="top" offset={[0, -10]} opacity={1} className="bg-slate-800 text-white border-slate-700">
                  <div className="font-semibold">{loc.locationName}</div>
                  <div className="text-xs text-slate-300 mt-1">{loc.vehicleCount} vehicles/min</div>
                </Tooltip>
                
                <Popup className="dark-popup">
                  <div className="p-1 min-w-[200px]">
                    <h3 className="font-bold text-slate-800 text-base mb-2 pb-2 border-b border-slate-200">{loc.locationName}</h3>
                    <div className="flex justify-between items-center mb-2">
                      <span className="text-slate-500 text-sm">Status:</span>
                      <span className={`text-xs font-bold px-2 py-1 rounded-md bg-opacity-20 text-${options.color.replace('#', '')} bg-[${options.color}]`}>
                        {loc.status}
                      </span>
                    </div>
                    <div className="flex justify-between items-center">
                      <span className="text-slate-500 text-sm">Volume:</span>
                      <span className="font-semibold text-slate-700">{loc.vehicleCount} v/m</span>
                    </div>
                    <div className="flex justify-between items-center mt-2 pt-2 border-t border-slate-200">
                      <span className="text-slate-500 text-xs">Last Updated:</span>
                      <span className="text-slate-500 text-xs">{new Date(loc.timestamp).toLocaleTimeString()}</span>
                    </div>
                  </div>
                </Popup>
              </CircleMarker>
            );
          })}
        </MapContainer>
      </div>
    </div>
  );
};

export default LiveMap;
