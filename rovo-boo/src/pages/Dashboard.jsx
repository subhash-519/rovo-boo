import { useEffect, useState } from "react";
import { Building2, IndianRupee, Pencil, Trash2, X } from "lucide-react";
import BASE_URL from "../api/api.js";

export default function Dashboard() {

    const [totalCompanies, setTotalCompanies] = useState(0);
    const [totalCollection, setTotalCollection] = useState(0);
    const [recentData, setRecentData] = useState([]);
    const [loading, setLoading] = useState(true);

    const [editItem, setEditItem] = useState(null);

    // ngrok fix header
    const headers = {
        "ngrok-skip-browser-warning": "true",
        "Content-Type": "application/json"
    };

    useEffect(() => {
        fetchDashboardData();
    }, []);



    async function fetchDashboardData() {

        try {

            console.log("Calling URL:", `${BASE_URL}/total-companies`);

            const [companiesRes, collectionRes, recentRes] =
                await Promise.all([
                    fetch(`${BASE_URL}/total-companies`, { headers }),
                    fetch(`${BASE_URL}/total-collection`, { headers }),
                    fetch(`${BASE_URL}/recent`, { headers })
                ]);

            if (!companiesRes.ok || !collectionRes.ok || !recentRes.ok)
                throw new Error("API request failed");

            const companies = await companiesRes.json();
            const collection = await collectionRes.json();
            const recent = await recentRes.json();

            setTotalCompanies(companies);
            setTotalCollection(collection);

            const formattedRecent = recent.map(item => ({
                id: item.id,
                company: item.companyName,
                amount: Number(item.amount),
                date: item.entryDate,
                srNo: item.srNo
            }));

            setRecentData(formattedRecent);

        }
        catch (error) {

            console.error("Fetch error:", error);

        }
        finally {

            setLoading(false);

        }
    }



    // DELETE RECORD
    async function handleDelete(id) {

        if (!id) return;

        if (!confirm("Delete this record?")) return;

        try {

            const res = await fetch(`${BASE_URL}/${id}`, {
                method: "DELETE",
                headers
            });

            if (!res.ok)
                throw new Error();

            setRecentData(prev =>
                prev.filter(item => item.id !== id)
            );

        }
        catch (error) {

            alert("Delete failed");
            console.error(error);

        }
    }



    // OPEN EDIT MODAL
    function handleEdit(item) {

        setEditItem({ ...item });

    }



    // UPDATE RECORD
    async function handleUpdate() {

        if (!editItem?.id) return;

        try {

            const body = {
                companyName: editItem.company,
                amount: Number(editItem.amount),
                entryDate: editItem.date,
                srNo: editItem.srNo
            };

            const res = await fetch(`${BASE_URL}/${editItem.id}`, {

                method: "PUT",

                headers,

                body: JSON.stringify(body)

            });

            if (!res.ok)
                throw new Error();

            alert("Record updated successfully");

            setEditItem(null);

            fetchDashboardData();

        }
        catch (error) {

            alert("Update failed");
            console.error(error);

        }
    }



    function formatDate(dateString) {

        if (!dateString) return "";

        const date = new Date(dateString);

        const today = new Date();
        const yesterday = new Date();

        yesterday.setDate(today.getDate() - 1);

        if (date.toDateString() === today.toDateString())
            return "Today";

        if (date.toDateString() === yesterday.toDateString())
            return "Yesterday";

        return date.toLocaleDateString();
    }



    if (loading)
        return <div className="p-6">Loading dashboard...</div>;



    return (
        <div>

            {/* Cards */}
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-6 mb-8">

                <div className="bg-white shadow rounded-xl p-6 flex justify-between">

                    <div>

                        <p>Total Companies</p>

                        <h3 className="text-3xl font-bold">
                            {totalCompanies}
                        </h3>

                    </div>

                    <Building2 />

                </div>


                <div className="bg-white shadow rounded-xl p-6 flex justify-between">

                    <div>

                        <p>Total Collection</p>

                        <h3 className="text-3xl font-bold">
                            ₹ {Number(totalCollection).toLocaleString()}
                        </h3>

                    </div>

                    <IndianRupee />

                </div>

            </div>



            {/* Recent Records */}
            <div className="space-y-4">

                {recentData.map(item => (

                    <div key={item.id}
                        className="bg-white shadow rounded-xl p-4">

                        <div className="grid grid-cols-[1fr_140px_140px_80px] items-center">

                            <div>{item.company}</div>

                            <div className="text-right">
                                ₹ {item.amount.toLocaleString()}
                            </div>

                            <div className="text-right">
                                {formatDate(item.date)}
                            </div>

                            <div className="flex justify-end gap-3">

                                <Pencil
                                    size={18}
                                    className="cursor-pointer text-blue-500"
                                    onClick={() => handleEdit(item)}
                                />

                                <Trash2
                                    size={18}
                                    className="cursor-pointer text-red-500"
                                    onClick={() => handleDelete(item.id)}
                                />

                            </div>

                        </div>

                    </div>

                ))}

            </div>



            {/* EDIT MODAL */}
            {editItem && (

                <div className="fixed inset-0 bg-black/30 flex justify-center items-center">

                    <div className="bg-white p-6 rounded-xl w-96">

                        <div className="flex justify-between mb-4">

                            <h3>Edit Record</h3>

                            <X
                                className="cursor-pointer"
                                onClick={() => setEditItem(null)}
                            />

                        </div>


                        <input
                            className="border w-full p-2 mb-3"
                            value={editItem.company}
                            onChange={(e) =>
                                setEditItem({
                                    ...editItem,
                                    company: e.target.value
                                })
                            }
                        />


                        <input
                            className="border w-full p-2 mb-3"
                            type="number"
                            value={editItem.amount}
                            onChange={(e) =>
                                setEditItem({
                                    ...editItem,
                                    amount: e.target.value
                                })
                            }
                        />


                        <input
                            className="border w-full p-2 mb-3"
                            type="date"
                            value={editItem.date}
                            onChange={(e) =>
                                setEditItem({
                                    ...editItem,
                                    date: e.target.value
                                })
                            }
                        />


                        <button
                            onClick={handleUpdate}
                            className="w-full text-white p-2 rounded"
                            style={{ backgroundColor: "#25366a" }}
                        >
                            Update

                        </button>

                    </div>

                </div>

            )}

        </div>
    );

}
