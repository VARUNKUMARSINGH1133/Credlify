import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import UserNavbar from "../../component/UserNavbar";

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

const CustomerDetail = () => {
  const { customerId } = useParams();
  const [customer, setCustomer] = useState(null);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    const token = localStorage.getItem('token');
    fetch(`${API_BASE_URL}/customer/${customerId}`, {
      headers: { 'Authorization': `Bearer ${token}` }
    })
      .then(res => {
        if (!res.ok) throw new Error('Failed to fetch customer');
        return res.json();
      })
      .then(setCustomer)
      .catch(err => setError(err.message));
  }, [customerId]);

  const handleUpdate = () => {
    navigate(`/customers/update/${customerId}`);
  };

  const handleDelete = async () => {
    if (!window.confirm('Are you sure you want to delete this customer?')) return;
    const token = localStorage.getItem('token');
    try {
      const res = await fetch(`${API_BASE_URL}/delete-customer/${customerId}`, {
        method: 'DELETE',
        headers: { 'Authorization': `Bearer ${token}` }
      });
      if (!res.ok) throw new Error('Failed to delete customer');
      navigate('/customers');
    } catch (err) {
      setError(err.message);
    }
  };

  if (error) return <div>{error}</div>;
  if (!customer) return <div>Loading...</div>;

  return (
    <div className="min-h-screen bg-gray-100">
      <UserNavbar />
      <div className="max-w-xl mx-auto mt-10 bg-white shadow-lg rounded-lg p-8">
        <h2 className="text-2xl font-bold mb-6 text-gray-800">{customer.name}</h2>
        <div className="space-y-2 mb-6">
          <p><strong>Email:</strong> {customer.email}</p>
          <p><strong>Phone:</strong> {customer.phone}</p>
          <p><strong>Relationship Type:</strong> {customer.relationshipType}</p>
          <p><strong>Notes:</strong> {customer.notes}</p>
        </div>
        <button
          onClick={handleUpdate}
          className="bg-yellow-600 hover:bg-yellow-700 text-white font-semibold py-2 px-4 rounded shadow mr-2"
        >
          Update Customer
        </button>
        <button
          onClick={handleDelete}
          className="bg-red-600 hover:bg-red-700 text-white font-semibold py-2 px-4 rounded shadow"
        >
          Delete Customer
        </button>
      </div>
    </div>
  );
};

export default CustomerDetail;