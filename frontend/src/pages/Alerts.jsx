import { useState, useEffect } from 'react';
import axios from 'axios';
import { AlertTriangle, CheckCircle, Clock, ShieldAlert, Zap } from 'lucide-react';

const API_BASE_URL = 'http://localhost:8082/api';

const Alerts = () => {
  const [alerts, setAlerts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const fetchAlerts = async () => {
    try {
      const response = await axios.get(`${API_BASE_URL}/alerts/unresolved`);
      setAlerts(response.data);
      setLoading(false);
    } catch (err) {
      console.error('Error fetching alerts:', err);
      setError('Failed to fetch alerts from server');
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchAlerts();
    const intervalId = setInterval(fetchAlerts, 5000);
    return () => clearInterval(intervalId);
  }, []);

  const handleAcknowledge = async (id) => {
    try {
      await axios.post(`${API_BASE_URL}/alerts/${id}/acknowledge`);
      fetchAlerts(); // Refresh list
    } catch (err) {
      console.error('Error acknowledging alert:', err);
    }
  };

  const handleResolve = async (id) => {
    try {
      await axios.post(`${API_BASE_URL}/alerts/${id}/resolve`);
      fetchAlerts(); // Refresh list
    } catch (err) {
      console.error('Error resolving alert:', err);
    }
  };

  if (loading && alerts.length === 0) {
    return (
      <div className="h-full flex items-center justify-center">
        <div className="w-12 h-12 border-4 border-blue-500/30 border-t-blue-500 rounded-full animate-spin"></div>
      </div>
    );
  }

  const getLevelColor = (level) => {
    switch (level) {
      case 'CRITICAL': return 'text-red-500 bg-red-500/10 border-red-500/20';
      case 'HIGH': return 'text-amber-500 bg-amber-500/10 border-amber-500/20';
      case 'MEDIUM': return 'text-yellow-500 bg-yellow-500/10 border-yellow-500/20';
      case 'LOW': return 'text-blue-500 bg-blue-500/10 border-blue-500/20';
      default: return 'text-slate-400 bg-slate-800 border-slate-700';
    }
  };

  const getLevelIcon = (level) => {
    switch (level) {
      case 'CRITICAL': return <ShieldAlert size={16} className="mr-2" />;
      case 'HIGH': return <AlertTriangle size={16} className="mr-2" />;
      case 'MEDIUM': return <Zap size={16} className="mr-2" />;
      default: return <Clock size={16} className="mr-2" />;
    }
  };

  return (
    <div className="space-y-6 animate-fade-in pb-8">
      {/* Header */}
      <div className="flex justify-between items-end">
        <div>
          <h1 className="text-3xl font-bold text-white mb-2 tracking-tight">Active Alerts</h1>
          <p className="text-slate-400">Manage and resolve traffic anomalies</p>
        </div>
        <div className="glass-card px-4 py-2 flex items-center space-x-2 border-amber-500/30 text-amber-400">
          <AlertTriangle size={18} />
          <span className="font-semibold">{alerts.length} Unresolved Issues</span>
        </div>
      </div>

      {/* Alerts Table */}
      <div className="glass-panel overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="text-xs text-slate-400 uppercase bg-slate-800/50 border-b border-slate-700/50">
              <tr>
                <th className="px-6 py-4 font-semibold tracking-wider">Severity</th>
                <th className="px-6 py-4 font-semibold tracking-wider">Location</th>
                <th className="px-6 py-4 font-semibold tracking-wider">Issue Description</th>
                <th className="px-6 py-4 font-semibold tracking-wider">Time</th>
                <th className="px-6 py-4 font-semibold tracking-wider">Status</th>
                <th className="px-6 py-4 font-semibold tracking-wider text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-700/50">
              {alerts.length === 0 ? (
                <tr>
                  <td colSpan="6" className="px-6 py-12 text-center text-slate-500">
                    <CheckCircle size={48} className="mx-auto mb-4 text-emerald-500/50" />
                    <p className="text-lg">All clear. No active alerts found.</p>
                  </td>
                </tr>
              ) : (
                alerts.map((alert) => (
                  <tr key={alert.id} className="hover:bg-slate-800/30 transition-colors duration-200">
                    <td className="px-6 py-4">
                      <div className={`inline-flex items-center px-2.5 py-1 rounded-full text-xs font-semibold border ${getLevelColor(alert.level)}`}>
                        {getLevelIcon(alert.level)}
                        {alert.level}
                      </div>
                    </td>
                    <td className="px-6 py-4 font-medium text-slate-200">{alert.locationName}</td>
                    <td className="px-6 py-4 text-slate-400">{alert.message}</td>
                    <td className="px-6 py-4 text-slate-400">
                      {new Date(alert.timestamp).toLocaleTimeString()}
                    </td>
                    <td className="px-6 py-4">
                      {alert.acknowledged ? (
                        <span className="flex items-center text-blue-400 text-xs font-medium">
                          <CheckCircle size={14} className="mr-1" /> Ack'd
                        </span>
                      ) : (
                        <span className="flex items-center text-amber-400 text-xs font-medium animate-pulse">
                          <Clock size={14} className="mr-1" /> Pending
                        </span>
                      )}
                    </td>
                    <td className="px-6 py-4 text-right">
                      <div className="flex justify-end space-x-2">
                        {!alert.acknowledged && (
                          <button
                            onClick={() => handleAcknowledge(alert.id)}
                            className="px-3 py-1.5 text-xs font-medium text-blue-400 hover:text-blue-300 hover:bg-blue-400/10 rounded border border-blue-400/20 transition-all"
                          >
                            Acknowledge
                          </button>
                        )}
                        <button
                          onClick={() => handleResolve(alert.id)}
                          className="px-3 py-1.5 text-xs font-medium text-emerald-400 hover:text-emerald-300 hover:bg-emerald-400/10 rounded border border-emerald-400/20 transition-all"
                        >
                          Resolve
                        </button>
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

export default Alerts;
