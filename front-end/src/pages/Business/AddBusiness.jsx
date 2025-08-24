import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import UserNavbar from '../../component/UserNavbar';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

const AddBusiness = () => {
  const [form, setForm] = useState({
    businessName: '',
    address: '',
    contactEmail: '',
    contactPhone: ''
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    const token = localStorage.getItem('token');
    if (!token) {
      setError('Not authenticated');
      setLoading(false);
      return;
    }

    try {
      const response = await fetch(`${API_BASE_URL}/business`, {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(form)
      });

      if (response.status === 401 || response.status === 403) {
        throw new Error('Unauthorized');
      }
      if (!response.ok) {
        const data = await response.json();
        throw new Error(data.message || 'Failed to add business');
      }

      navigate('/');
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-gray-100">
      <UserNavbar />
      <div className="max-w-lg mx-auto mt-10 bg-white shadow-lg rounded-lg p-8">
        <h2 className="text-2xl font-bold mb-6 text-gray-800">Add a New Business</h2>
        <form onSubmit={handleSubmit} className="space-y-5">
          <div>
            <label className="block font-semibold text-gray-700 mb-1">Business Name</label>
            <input
              type="text"
              name="businessName"
              value={form.businessName}
              onChange={handleChange}
              required
              className="w-full border rounded px-3 py-2"
              placeholder="Enter business name"
            />
          </div>
          <div>
            <label className="block font-semibold text-gray-700 mb-1">Address</label>
            <input
              type="text"
              name="address"
              value={form.address}
              onChange={handleChange}
              required
              className="w-full border rounded px-3 py-2"
              placeholder="Enter address"
            />
          </div>
          <div>
            <label className="block font-semibold text-gray-700 mb-1">Contact Email</label>
            <input
              type="email"
              name="contactEmail"
              value={form.contactEmail}
              onChange={handleChange}
              required
              className="w-full border rounded px-3 py-2"
              placeholder="Enter contact email"
            />
          </div>
          <div>
            <label className="block font-semibold text-gray-700 mb-1">Contact Phone</label>
            <input
              type="text"
              name="contactPhone"
              value={form.contactPhone}
              onChange={handleChange}
              required
              className="w-full border rounded px-3 py-2"
              placeholder="Enter contact phone"
            />
          </div>
          <button
            type="submit"
            disabled={loading}
            className="bg-blue-600 hover:bg-blue-700 text-white font-semibold py-2 px-4 rounded shadow w-full"
          >
            {loading ? 'Adding...' : 'Add Business'}
          </button>
          {error && <div className="text-red-600 font-semibold mt-2">{error}</div>}
        </form>
      </div>
    </div>
  );
};

export default AddBusiness;
