import React, { useContext, useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { AuthContext } from '../../context/AuthContext';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

const ExportCsvButton = ({ ledgerId, token }) => {
  const [downloading, setDownloading] = useState(false);
  const handleExport = async () => {
    setDownloading(true);
    try {
      const res = await fetch(`${API_BASE_URL}/ledger/${ledgerId}/export/csv`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      if (!res.ok) throw new Error('Failed to export CSV');
      const blob = await res.blob();
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `ledger_${ledgerId}_transactions.csv`;
      document.body.appendChild(a);
      a.click();
      a.remove();
      window.URL.revokeObjectURL(url);
    } catch (err) {
      alert(err.message);
    }
    setDownloading(false);
  };
  return (
    <button
      onClick={handleExport}
      className="bg-yellow-500 hover:bg-yellow-600 text-white px-2 py-1 rounded mx-1"
      disabled={downloading}
    >
      {downloading ? 'Exporting...' : 'Export CSV'}
    </button>
  );
};

const LedgerBalanceButton = ({ ledgerId, token }) => {
  const [balance, setBalance] = useState(null);
  const [loading, setLoading] = useState(false);
  const handleClick = async () => {
    setLoading(true);
    try {
      const res = await fetch(`${API_BASE_URL}/balance/${ledgerId}`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      if (!res.ok) throw new Error('Failed to fetch balance');
      const data = await res.json();
      setBalance(data);
    } catch (err) {
      setBalance('Error:', err);
    }
    setLoading(false);
  };
  return (
    <>
      <button
        onClick={handleClick}
        className="bg-blue-500 hover:bg-blue-600 text-white px-2 py-1 rounded mx-1"
        disabled={loading}
      >
        {loading ? 'Checking...' : 'Check Balance'}
      </button>
      {balance !== null && (
        <span className="ml-2 text-gray-700 font-semibold">
          Balance: {balance}
        </span>
      )}
    </>
  );
};

const SelectLedger = () => {
  const { user, token } = useContext(AuthContext);
  const [ledgers, setLedgers] = useState([]);
  const [customerId, setCustomerId] = useState('');
  const [openingBalance, setOpeningBalance] = useState('');
  const [message, setMessage] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    if (user?.role === 'OWNER' && token) {
      const fetchLedgers = async () => {
        try {
          const res = await fetch(`${API_BASE_URL}/getallledger`, {
            headers: { Authorization: `Bearer ${token}` },
          });
          if (!res.ok) throw new Error('Failed to fetch ledgers');
          const data = await res.json();
          setLedgers(data);
        } catch (err) {
          setMessage(err.message);
        }
      };
      fetchLedgers();
    }
  }, [user, token]);

  const handleAddLedger = async (e) => {
    e.preventDefault();
    setMessage('');
    try {
      const res = await fetch(`${API_BASE_URL}/createledger`, {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          customerId: Number(customerId),
          openingBalance: Number(openingBalance),
        }),
      });
      const result = await res.json();
      if (!res.ok) throw new Error(result.error || 'Failed to create ledger');
      setLedgers([...ledgers, result]);
      setMessage('Ledger created!');
      setCustomerId('');
      setOpeningBalance('');
    } catch (err) {
      setMessage(err.message);
    }
  };

  if (!user || user.role !== 'OWNER') {
    return <div className="text-red-600">Access denied: OWNERs only.</div>;
  }

  return (
    <div className="max-w-2xl mx-auto p-6 bg-white rounded shadow">
      <h2 className="text-2xl font-bold mb-6 text-gray-800">All Ledgers</h2>
      <form onSubmit={handleAddLedger} className="mb-6 flex gap-3">
        <input
          type="number"
          placeholder="Customer ID"
          value={customerId}
          onChange={e => setCustomerId(e.target.value)}
          required
          className="border px-3 py-2 rounded w-1/3"
        />
        <input
          type="number"
          placeholder="Opening Balance"
          value={openingBalance}
          onChange={e => setOpeningBalance(e.target.value)}
          required
          className="border px-3 py-2 rounded w-1/3"
        />
        <button type="submit" className="bg-green-600 hover:bg-green-700 text-white px-4 py-2 rounded">
          Add Ledger
        </button>
      </form>
      {message && <div className="text-blue-600 mb-4">{message}</div>}
      <ul>
        {ledgers.map(ledger => (
          <li key={ledger.id} className="mb-4 p-4 border rounded flex flex-col md:flex-row md:items-center md:justify-between bg-gray-50">
            <div>
              <span className="font-semibold text-gray-800">
                Ledger {ledger.id}
              </span>
              <span className="ml-3 text-gray-600">
                (Customer: {ledger.customer?.id || 'N/A'}, Balance: {ledger.currentBalance})
              </span>
            </div>
            <div className="mt-2 md:mt-0 flex flex-wrap gap-2">
              <button
                className="bg-purple-600 hover:bg-purple-700 text-white px-3 py-1 rounded"
                onClick={() => navigate(`/record-payment/${ledger.id}`)}
              >
                Select
              </button>
              <ExportCsvButton ledgerId={ledger.id} token={token} />
              <LedgerBalanceButton ledgerId={ledger.id} token={token} />
            </div>
          </li>
        ))}
      </ul>
    </div>
  );
};

export default SelectLedger;
