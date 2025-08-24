import React, { useState, useContext } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { AuthContext } from '../../context/AuthContext';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

const RecordPayment = () => {
  const { ledgerId } = useParams();
  const { token } = useContext(AuthContext);

  const [amount, setAmount] = useState('');
  const [type, setType] = useState('CREDIT');
  const [dueDate, setDueDate] = useState('');
  const [message, setMessage] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setMessage('');
    setSubmitting(true);

    const body = {
      amount: parseFloat(amount),
      type,
      dueDate: dueDate || null, // Send null if not provided
    };

    try {
      const res = await fetch(`${API_BASE_URL}/entries/${ledgerId}`, {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(body),
      });
      if (!res.ok) {
        const error = await res.json();
        throw new Error(error.error || 'Failed to record payment');
      }
      setMessage('Payment recorded successfully!');
      setTimeout(() => {
        navigate(`/ledgers/${ledgerId}`);
      }, 1000); // Short delay for user feedback
    } catch (err) {
      setMessage(err.message);
    }
    setSubmitting(false);
  };

  return (
    <div className="max-w-md mx-auto bg-white shadow rounded p-6 mt-8">
      <h2 className="text-2xl font-bold mb-4 text-gray-800">
        Record Payment for Ledger #{ledgerId}
      </h2>
      <form onSubmit={handleSubmit} className="space-y-4">
        <div>
          <label className="block mb-1 font-semibold text-gray-700">Amount</label>
          <input
            type="number"
            min="0"
            step="0.01"
            value={amount}
            onChange={e => setAmount(e.target.value)}
            required
            className="w-full px-3 py-2 border rounded focus:outline-none focus:ring-2 focus:ring-blue-400"
            placeholder="Enter amount"
          />
        </div>
        <div>
          <label className="block mb-1 font-semibold text-gray-700">Type</label>
          <select
            value={type}
            onChange={e => setType(e.target.value)}
            className="w-full px-3 py-2 border rounded focus:outline-none focus:ring-2 focus:ring-blue-400"
          >
            <option value="CREDIT">Credit</option>
            <option value="DEBIT">Debit</option>
          </select>
        </div>
        {type === 'CREDIT' && (
          <div>
            <label className="block mb-1 font-semibold text-gray-700">Due Date (optional)</label>
            <input
              type="date"
              value={dueDate}
              onChange={e => setDueDate(e.target.value)}
              className="w-full px-3 py-2 border rounded focus:outline-none focus:ring-2 focus:ring-blue-400"
            />
          </div>
        )}
        <button
          type="submit"
          disabled={submitting}
          className="w-full py-2 px-4 bg-green-600 text-white rounded hover:bg-green-700 transition"
        >
          {submitting ? 'Submitting...' : 'Record Payment'}
        </button>
      </form>
      {message && (
        <div className={`mt-4 text-center ${message.includes('success') ? 'text-green-600' : 'text-red-600'}`}>
          {message}
        </div>
      )}
    </div>
  );
};

export default RecordPayment;
