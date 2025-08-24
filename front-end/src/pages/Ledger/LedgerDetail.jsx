import React, { useContext, useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { AuthContext } from '../../context/AuthContext';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

const STATUS_OPTIONS = [
  { value: 'ALL', label: 'All' },
  { value: 'PAID', label: 'Paid' },
  { value: 'PENDING', label: 'Pending' },
  { value: 'OVERDUE', label: 'Overdue' },
  { value: 'DISPUTE', label: 'Dispute' },
];

const LedgerDetail = () => {
  const { ledgerId } = useParams();
  const { user, token } = useContext(AuthContext);

  const [ledgerEntries, setLedgerEntries] = useState([]);
  const [loadingEntries, setLoadingEntries] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');

  useEffect(() => {
    if (user?.role === 'OWNER' && token) {
      const fetchEntries = async () => {
        setLoadingEntries(true);
        setError('');
        try {
          let url;
          if (statusFilter === 'ALL') {
            url = `${API_BASE_URL}/getallledgerentry/${ledgerId}`;
          } else {
            url = `${API_BASE_URL}/entries/status/${ledgerId}/${statusFilter}`;
          }
          const res = await fetch(url, {
            headers: { Authorization: `Bearer ${token}` },
          });
          if (!res.ok) throw new Error('Failed to fetch ledger entries');
          const data = await res.json();
          setLedgerEntries(data);
        } catch (err) {
          setError(err.message);
        } finally {
          setLoadingEntries(false);
        }
      };
      fetchEntries();
    }
  }, [ledgerId, user, token, statusFilter]);

  return (
    <div className="max-w-2xl mx-auto mt-10 p-6 bg-white rounded shadow">
      <h2 className="text-2xl font-bold mb-6 text-blue-700">Ledger #{ledgerId} Entries</h2>
      <div className="mb-6 flex items-center gap-3">
        <label className="font-semibold text-gray-700">Filter by Status:</label>
        <select
          value={statusFilter}
          onChange={e => setStatusFilter(e.target.value)}
          className="border px-2 py-1 rounded"
        >
          {STATUS_OPTIONS.map(opt => (
            <option key={opt.value} value={opt.value}>{opt.label}</option>
          ))}
        </select>
      </div>

      {/* Alerts */}
      {success && (
        <div className="mb-4 p-3 bg-green-100 text-green-800 rounded shadow">
          {success}
        </div>
      )}
      {error && (
        <div className="mb-4 p-3 bg-red-100 text-red-800 rounded shadow">
          {error}
        </div>
      )}

      {loadingEntries ? (
        <div className="flex justify-center items-center h-32">
          <svg className="animate-spin h-8 w-8 text-blue-600" viewBox="0 0 24 24">
            <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" fill="none"/>
            <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8H4z"/>
          </svg>
          <span className="ml-3 text-blue-600 font-semibold">Loading entries...</span>
        </div>
      ) : (
        <>
          {ledgerEntries.length === 0 ? (
            <div className="text-gray-500 text-center mt-8">
              No entries found for this ledger.
            </div>
          ) : (
            <ul className="mb-8">
              {ledgerEntries.map(entry => (
                <li key={entry.id} className="mb-4 p-4 bg-blue-50 rounded shadow">
                  <div className="flex justify-between items-center">
                    <span className="font-bold text-blue-800">
                      {entry.type} {entry.amount}
                    </span>
                    <span className={`px-2 py-1 rounded text-xs font-semibold ${
                      entry.status === 'PAID'
                        ? 'bg-green-200 text-green-800'
                        : entry.status === 'OVERDUE'
                        ? 'bg-red-200 text-red-800'
                        : entry.status === 'DISPUTE'
                        ? 'bg-pink-200 text-pink-800'
                        : 'bg-yellow-200 text-yellow-800'
                    }`}>
                      {entry.status}
                    </span>
                  </div>
                  <div className="text-sm text-gray-700">Due: {entry.dueDate || 'N/A'}</div>
                  <div className="text-xs text-gray-500 mt-2">
                    Created: {entry.createdAt?.slice(0, 19).replace('T', ' ')}
                  </div>
                </li>
              ))}
            </ul>
          )}
        </>
      )}
    </div>
  );
};

export default LedgerDetail;