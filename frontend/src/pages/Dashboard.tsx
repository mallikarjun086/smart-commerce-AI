import React, { useEffect, useState } from 'react';
import { AlertTriangle, TrendingUp, CheckCircle, Clock } from 'lucide-react';

export default function Dashboard() {
  const [orders, setOrders] = useState([]);

  useEffect(() => {
    fetch('http://localhost:8080/api/orders')
      .then(res => res.json())
      .then(data => setOrders(data))
      .catch(err => console.error("Could not fetch orders:", err));
  }, []);

  return (
    <div className="p-8">
      <header className="mb-8">
        <h1 className="text-3xl font-bold bg-gradient-to-r from-blue-400 to-indigo-500 bg-clip-text text-transparent">
          SmartCommerce AI
        </h1>
        <p className="text-slate-400 mt-2">Intelligent Order Failure Recovery System</p>
      </header>

      <div className="grid grid-cols-1 md:grid-cols-4 gap-6 mb-8">
        <StatCard icon={<TrendingUp className="text-indigo-400"/>} title="Total Orders" value="1,248" />
        <StatCard icon={<AlertTriangle className="text-red-400"/>} title="Predicted Failures" value="12" />
        <StatCard icon={<CheckCircle className="text-green-400"/>} title="Recovered" value="8" />
        <StatCard icon={<Clock className="text-blue-400"/>} title="Pending" value="4" />
      </div>

      <div className="bg-slate-800 rounded-xl p-6 border border-slate-700 shadow-xl">
        <h2 className="text-xl font-semibold mb-4">Recent Order Analytics</h2>
        {orders.length === 0 ? (
          <div className="text-slate-500 text-center py-8">No orders found. Connect backend to view live data.</div>
        ) : (
          <table className="w-full text-left">
            <thead>
              <tr className="border-b border-slate-700 text-slate-400">
                <th className="pb-3">Order ID</th>
                <th className="pb-3">Amount</th>
                <th className="pb-3">State</th>
                <th className="pb-3">Risk Score</th>
              </tr>
            </thead>
            <tbody>
              {orders.map((o: any) => (
                <tr key={o.id} className="border-b border-slate-700/50">
                  <td className="py-3">#{o.id}</td>
                  <td className="py-3">${o.amount}</td>
                  <td className="py-3">
                    <span className="px-2 py-1 rounded-full text-xs bg-slate-700">{o.state}</span>
                  </td>
                  <td className="py-3 text-red-400">{(o.riskScore * 100).toFixed(1)}%</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}

function StatCard({ icon, title, value }: any) {
  return (
    <div className="bg-slate-800 p-6 rounded-xl border border-slate-700 shadow-lg flex items-center space-x-4 hover:border-indigo-500 transition-colors">
      <div className="p-3 bg-slate-700/50 rounded-lg">
        {icon}
      </div>
      <div>
        <p className="text-sm text-slate-400">{title}</p>
        <p className="text-2xl font-bold">{value}</p>
      </div>
    </div>
  );
}
