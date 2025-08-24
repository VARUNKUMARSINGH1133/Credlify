import React, { useContext, useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { AuthContext } from '../../context/AuthContext';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

const AllLedgers = () => {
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
    <div>
      <h2 className="text-xl font-bold mb-4">All Ledgers</h2>
      <form onSubmit={handleAddLedger} className="mb-4 flex gap-2">
        <input
          type="number"
          placeholder="Customer ID"
          value={customerId}
          onChange={e => setCustomerId(e.target.value)}
          required
          className="border px-2 py-1"
        />
        <input
          type="number"
          placeholder="Opening Balance"
          value={openingBalance}
          onChange={e => setOpeningBalance(e.target.value)}
          required
          className="border px-2 py-1"
        />
        <button type="submit" className="bg-green-600 text-white px-3 py-1 rounded">
          Add Ledger
        </button>
      </form>
      {message && <div className="text-blue-600 mb-2">{message}</div>}
      <ul className="space-y-4">
  {ledgers.map(ledger => (
    <li
      key={ledger.id}
      className="p-4 bg-white rounded shadow flex flex-col md:flex-row md:items-center md:justify-between hover:bg-blue-50 transition"
    >
      <div>
        <span className="font-bold text-blue-700 text-lg">
          Ledger #{ledger.id}
        </span>
        <span className="ml-3 text-gray-600">
          Customer: <span className="font-semibold">{ledger.customer?.id || 'N/A'}</span>
        </span>
        <span className="ml-3 text-gray-800">
          Balance: <span className="font-bold">{ledger.currentBalance}</span>
        </span>
      </div>
      <button
        className="mt-3 md:mt-0 bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded shadow font-semibold transition"
        onClick={() => navigate(`/ledgers/${ledger.id}`)}
      >
        View Details
      </button>
    </li>
  ))}
    </ul>
    </div>
  );
};

export default AllLedgers;


