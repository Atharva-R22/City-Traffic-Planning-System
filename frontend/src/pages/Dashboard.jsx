import { useState, useEffect } from 'react';
import axios from 'axios';
import { Activity, AlertTriangle, MapPin, CheckCircle, Clock } from 'lucide-react';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Area, AreaChart } from 'recharts';

const API_BASE_URL = 'http://localhost:8082/api';

const Dashboard = () => {
  const [overview, setOverview] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchDashboardData = async () => {
      try {
        const response = await axios.get(`${API_BASE_URL}/dashboard/overview`);
        setOverview(response.data);
        setLoading(false);
      } catch (err) {
        console.error('Error fetching dashboard data:', err);
        setError('Failed to connect to backend API');
        setLoading(false);
      }
    };

    fetchDashboardData();
    // Refresh every 5 seconds to show real-time nature
    const intervalId = setInterval(fetchDashboardData, 5000);
    return () => clearInterval(intervalId);
  }, []);

  if (loading) {
    return (
      <div className="h-full flex items-center justify-center">
        <div className="flex flex-col items-center space-y-4">
          <div className="w-12 h-12 border-4 border-blue-500/30 border-t-blue-500 rounded-full animate-spin"></div>
          <p className="text-slate-400 font-medium tracking-wide">Initializing Core Systems...</p>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="h-full flex flex-col items-center justify-center space-y-4">
        <div className="w-20 h-20 bg-red-500/10 rounded-full flex items-center justify-center text-red-500">
          <AlertTriangle size={40} />
        </div>
        <h2 className="text-2xl font-bold text-slate-200">Connection Error</h2>
        <p className="text-slate-400">{error}</p>
        <p className="text-sm text-slate-500">Ensure the Spring Boot backend is running on port 8082</p>
      </div>
    );
  }

  // Transform currentTraffic for Recharts
  const trafficChartData = overview?.currentTraffic?.map(item => ({
    name: item.locationName,
    vehicles: item.vehicleCount,
  })) || [];

  return (
    <div className="space-y-8 animate-fade-in pb-8">
      {/* Header */}
      <div className="flex justify-between items-end">
        <div>
          <h1 className="text-3xl font-bold text-white mb-2 tracking-tight">Intelligence Overview</h1>
          <p className="text-slate-400">Real-time smart city traffic monitoring</p>
        </div>
        <div className="glass-card px-4 py-2 flex items-center space-x-2">
          <Clock size={16} className="text-slate-400" />
          <span className="text-sm text-slate-300 font-medium">
            {new Date(overview?.lastUpdated).toLocaleTimeString()}
          </span>
        </div>
      </div>

      {/* Metrics Row */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        <MetricCard 
          title="Active Locations" 
          value={overview?.totalLocations || 0} 
          icon={MapPin} 
          color="blue" 
          trend="+12% today"
        />
        <MetricCard 
          title="Avg Vehicle Count" 
          value={Math.round(overview?.currentTraffic?.reduce((acc, curr) => acc + curr.vehicleCount, 0) / (overview?.currentTraffic?.length || 1)) || 0} 
          icon={Activity} 
          color="emerald" 
          trend="Stable"
        />
        <MetricCard 
          title="Unresolved Alerts" 
          value={overview?.unresolvedAlerts || 0} 
          icon={AlertTriangle} 
          color="warning" 
          trend="Needs attention"
        />
        <MetricCard 
          title="Critical Alerts" 
          value={overview?.criticalAlerts || 0} 
          icon={AlertTriangle} 
          color="critical" 
          trend="Immediate action"
        />
      </div>

      {/* Charts Row */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Main Chart */}
        <div className="lg:col-span-2 glass-panel p-6 flex flex-col">
          <div className="mb-6 flex justify-between items-center">
            <h2 className="text-lg font-bold text-white">Live Traffic Volume by Location</h2>
            <div className="flex space-x-2">
              <span className="flex items-center text-xs text-slate-400">
                <span className="w-2 h-2 rounded-full bg-blue-500 mr-2"></span> Vehicles
              </span>
            </div>
          </div>
          <div className="flex-1 min-h-[300px]">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={trafficChartData} margin={{ top: 10, right: 10, left: -20, bottom: 0 }}>
                <defs>
                  <linearGradient id="colorVehicles" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#3b82f6" stopOpacity={0.3}/>
                    <stop offset="95%" stopColor="#3b82f6" stopOpacity={0}/>
                  </linearGradient>
                </defs>
                <CartesianGrid strokeDasharray="3 3" stroke="#334155" vertical={false} />
                <XAxis dataKey="name" stroke="#64748b" fontSize={12} tickLine={false} axisLine={false} />
                <YAxis stroke="#64748b" fontSize={12} tickLine={false} axisLine={false} />
                <Tooltip 
                  contentStyle={{ backgroundColor: '#1e293b', borderColor: '#334155', borderRadius: '0.5rem' }}
                  itemStyle={{ color: '#e2e8f0' }}
                />
                <Area type="monotone" dataKey="vehicles" stroke="#3b82f6" strokeWidth={3} fillOpacity={1} fill="url(#colorVehicles)" />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* System Status / Recent Alerts */}
        <div className="glass-panel p-6 flex flex-col">
          <h2 className="text-lg font-bold text-white mb-6">Recent Alerts</h2>
          <div className="flex-1 space-y-4 overflow-y-auto pr-2">
            {overview?.recentAlerts?.length > 0 ? (
              overview.recentAlerts.slice(0, 5).map(alert => (
                <div key={alert.id} className="glass-card p-4 flex items-start space-x-3 border-l-2 border-l-amber-500">
                  <div className={`p-2 rounded-lg bg-amber-500/10 text-amber-500`}>
                    <AlertTriangle size={16} />
                  </div>
                  <div>
                    <h4 className="text-sm font-semibold text-white">{alert.locationName}</h4>
                    <p className="text-xs text-slate-400 mt-1">{alert.message}</p>
                    <p className="text-xs text-slate-500 mt-2">{new Date(alert.timestamp).toLocaleTimeString()}</p>
                  </div>
                </div>
              ))
            ) : (
              <div className="h-full flex flex-col items-center justify-center text-slate-500 space-y-2">
                <CheckCircle size={32} className="text-emerald-500/50" />
                <p>No recent alerts</p>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

const MetricCard = ({ title, value, icon: Icon, color, trend }) => {
  const colorMap = {
    blue: 'from-blue-500/20 to-blue-500/5 text-blue-500 border-blue-500/20',
    emerald: 'from-emerald-500/20 to-emerald-500/5 text-emerald-500 border-emerald-500/20',
    warning: 'from-amber-500/20 to-amber-500/5 text-amber-500 border-amber-500/20',
    critical: 'from-red-500/20 to-red-500/5 text-red-500 border-red-500/20'
  };

  return (
    <div className="glass-panel p-6 relative overflow-hidden group">
      <div className={`absolute top-0 right-0 w-32 h-32 bg-gradient-to-br ${colorMap[color].split(' ')[0]} rounded-full blur-3xl -translate-y-1/2 translate-x-1/2 group-hover:scale-110 transition-transform duration-500`}></div>
      <div className="relative z-10 flex flex-col h-full">
        <div className="flex justify-between items-start mb-4">
          <div className={`p-3 rounded-xl bg-slate-800 border ${colorMap[color].split(' ')[3]}`}>
            <Icon size={24} className={colorMap[color].split(' ')[2]} />
          </div>
        </div>
        <h3 className="text-slate-400 text-sm font-medium mb-1">{title}</h3>
        <div className="flex items-end space-x-2">
          <span className="text-3xl font-bold text-white tracking-tight">{value}</span>
          <span className="text-xs text-slate-500 mb-1">{trend}</span>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;
