import React, { useState } from 'react';

const UpdateOverdueButton = () => {
  const [loading, setLoading] = useState(false);
  const [msg, setMsg] = useState('');
  const token = localStorage.getItem('token');
  const API_BASE_URL= import.meta.env.VITE_API_BASE_URL;
  const handleUpdate = async () => {
    setLoading(true);
    setMsg('');
    try {
      const res = await fetch(`${API_BASE_URL}/entries/update-overdue`, {
        method: 'POST',
        headers: { Authorization: `Bearer ${token}` },
      });
      if (!res.ok) throw new Error('Failed to update overdue statuses');
      setMsg('Overdue statuses updated!');
    } catch (err) {
      setMsg(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="mb-6">
      <button
        onClick={handleUpdate}
        disabled={loading}
        className="bg-gray-500 hover:bg-gray-700 text-white font-semibold py-2 px-4 rounded shadow"
      >
        {loading ? 'Updating...' : 'Update Overdue Statuses'}
      </button>
      {msg && <div className="mt-2 text-blue-700">{msg}</div>}
    </div>
  );
};
export default UpdateOverdueButton;

