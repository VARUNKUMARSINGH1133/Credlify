import React, { useEffect, useState } from "react";
import Navbar from "../../component/Navbar";
const SummaryCard = ({ label, count, icon, color }) => (
  <div className={`rounded-lg shadow-md p-6 flex flex-col items-center ${color}`}>
    <div className="text-4xl mb-2">{icon}</div>
    <div className="text-xl font-semibold">{label}</div>
    <div className="text-3xl font-bold mt-2">{count}</div>
  </div>
);

const Home = () => {
  const [metrics, setMetrics] = useState({
    ownerCount: 3,
    customerCount: 31,
    staffCount: 10,
    businessCount: 5,
  })
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetch("/api/admin/metrics")
      .then((res) => res.json())
      .then((data) => {
        setMetrics({businessCount: data.businessCount ?? data.business_count ?? 8,
        ownerCount: data.ownerCount ?? data.owner_count ?? 4,
        staffCount: data.staffCount ?? data.staff_count ?? 13,
        customerCount: data.customerCount ?? data.customer_count ?? 20,});
        setLoading(false);
      })
      .catch(() => setLoading(false));
  }, []);

  if (loading) {
    return <div className="text-center py-10">Loading...</div>;
  }

  return (
    <div>  <Navbar/>
    <div className="min-h-screen bg-gray-50 p-8">

      <h1 className="text-3xl font-bold mb-8 text-gray-800">Admin Dashboard</h1>
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
        <SummaryCard
          label="Businesses"
          count={metrics.businessCount}
          color="bg-blue-100 text-blue-600"
        />
        <SummaryCard
          label="Owners"
          count={metrics.ownerCount}
          color="bg-green-100 text-green-600"
        />
        <SummaryCard
          label="Staff"
          count={metrics.staffCount}
          color="bg-yellow-100 text-yellow-600"
        />
        <SummaryCard
          label="Customers"
          count={metrics.customerCount}
          color="bg-purple-100 text-purple-600"
        />
      </div>
    </div>
    </div>

  );
};

export default Home;
