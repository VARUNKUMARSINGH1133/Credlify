import React, { useContext,useState } from 'react';
import { AuthContext } from '../context/AuthContext';
import { Link, useNavigate } from 'react-router-dom';
import ChangePassword from '../pages/ChangePassword/ChangePassword';

const Navbar = () => {
  const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;
  const { user, token, logout } = useContext(AuthContext);
  const navigate = useNavigate();

  const orgName = "Credlify";
  const [showModal, setShowModal] = useState(false);
  const [showAnalyticsModal, setShowAnalyticsModal] = useState(false);
  const [analyticsData, setAnalyticsData] = useState(null);

  const handleProfileClick = () => {
    if (user && user.userId) {
      navigate(`/admin/profile/me/${user.userId}`);
    } else {
      navigate('/admin/profile');
    }
  };

  const handleLogoutClick = () => {
    if (logout) {
      logout();
      navigate('/admin/login');
    }
  };

  const handleShowAnalytics = async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/analytics`, {
        method: "GET",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`,
        },
      });
      const data = await response.json();
      setAnalyticsData(data);
      setShowAnalyticsModal(true);
    } catch (error) {
      setShowAnalyticsModal(false);
    }
  };

  const handleCloseAnalyticsModal = () => {
    setShowAnalyticsModal(false);
    setAnalyticsData(null);
  };

  return (
    <nav className="bg-white shadow flex items-center justify-between px-6 py-4">
      <div className="text-2xl font-bold text-orange-500">{orgName}</div>
      <div className="flex space-x-6">
        <Link to="/admin" className="text-gray-700 hover:text-blue-600 font-medium">Home</Link>
        {!user || !token ? (
          <>
            <Link to="/admin/login" className="text-gray-700 hover:text-blue-600 font-medium">Login</Link>
            <Link to="/register" className="text-gray-700 hover:text-green-600 font-medium">Sign Up</Link>
          </>
        ) : (
          <>
            <button
              onClick={handleProfileClick}
              className="text-gray-700 hover:text-blue-600 font-medium"
            >
              My Profile
            </button>
            <button
              onClick={() => setShowModal(true)}
              className="text-gray-700 hover:text-purple-600 font-medium"
            >
              Change Password
            </button>
            <button
              onClick={handleShowAnalytics}
              className="  text-black px-5 py-2  text-sm font-semibold "
            >
              Analytics
            </button>
            <button

              onClick={handleLogoutClick}
              className="text-gray-700 hover:text-red-600 font-medium"
            >
              Logout
            </button>
          </>
        )}
      </div>
      <div className="flex items-center">
        {user && user.role && (
          <span className="ml-4 px-3 py-1 rounded-full bg-blue-100 text-blue-700 text-sm font-semibold uppercase">
            {user.role}
          </span>
        )}
      </div>

      {showAnalyticsModal && (
        <div className="fixed inset-0 flex items-center justify-center bg-black bg-opacity-30 z-50">
          <div className="bg-white rounded-xl shadow-lg w-full max-w-md p-6 border border-[#f0f1f3] relative">
            <button
              onClick={handleCloseAnalyticsModal}
              className="absolute top-4 right-4 text-gray-400 hover:text-gray-700 text-xl font-bold"
              aria-label="Close"
            >
              &times;
            </button>
            <h2 className="text-lg font-semibold text-gray-700 mb-4 text-center">
              Analytics Summary
            </h2>
            {analyticsData ? (
              analyticsData.error ? (
                <div className="text-red-500 text-center">{analyticsData.error}</div>
              ) : (
                <div>
                  <div className="space-y-2 text-center mb-6">
                    <div>
                      <span className="font-semibold text-gray-600">Total Credit: </span>
                      <span className="text-[#2563eb] font-bold">{analyticsData.totalPayables}</span>
                    </div>
                    <div>
                      <span className="font-semibold text-gray-600">Total Debit: </span>
                      <span className="text-[#e53e3e] font-bold">{analyticsData.totalReceivables}</span>
                    </div>
                    <div>
                      <span className="font-semibold text-gray-600">Cash Flow: </span>
                      <span className="text-[#38a169] font-bold">{analyticsData.cashFlow}</span>
                    </div>
                  </div>
                  {/* Top Customer Section */}
                  <div className="mb-6">
                    <h3 className="text-md font-semibold text-gray-700 mb-2 text-left">Top Customer (PAID)</h3>
                    {analyticsData.topPaidCustomer ? (
                      <div className="flex flex-col text-left bg-blue-50 rounded-lg p-3 mb-2">
                        <span className="font-medium text-gray-800">
                          {analyticsData.topPaidCustomer.name}
                        </span>
                        <span className="text-sm text-gray-500">
                          Paid Transactions: <span className="font-semibold">{analyticsData.topPaidCustomer.paidCount}</span>
                        </span>
                      </div>
                    ) : (
                      <div className="text-gray-400 text-center">No paid customers yet.</div>
                    )}
                  </div>
                  {/* Overdue Customers Section */}
                  <div>
                    <h3 className="text-md font-semibold text-gray-700 mb-2 text-left">Overdue Customers</h3>
                    {analyticsData.overdueEntries && analyticsData.overdueEntries.length > 0 ? (
                      <ul className="divide-y divide-gray-200">
                        {analyticsData.overdueEntries.map((entry, idx) => (
                          <li key={idx} className="py-2 flex flex-col text-left">
                            <span className="font-medium text-gray-800">{entry.customerName}</span>
                            <span className="text-sm text-gray-500">
                              Amount: <span className="font-semibold">{entry.amount}</span> | Due: <span className="font-semibold">{entry.dueDate}</span> | Status: <span className="font-semibold">{entry.status}</span>
                            </span>
                          </li>
                        ))}
                      </ul>
                    ) : (
                      <div className="text-gray-400 text-center">No overdue customers.</div>
                    )}
                  </div>
                </div>
              )
            ) : (
              <div className="text-gray-400 text-center">Loading...</div>
            )}
          </div>
        </div>
      )}
    </nav>
  );
};

export default Navbar;