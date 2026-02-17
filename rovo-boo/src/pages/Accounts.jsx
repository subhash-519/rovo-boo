import { useEffect, useState } from "react";
import { IndianRupee, Search, Pencil, Trash2, X } from "lucide-react";
import BASE_URL from "../api/api.js";

export default function Accounts() {

    const [collections, setCollections] = useState([]);
    const [totalCollection, setTotalCollection] = useState(0);
    const [todayCollection, setTodayCollection] = useState(0);
    const [search, setSearch] = useState("");
    const [loading, setLoading] = useState(true);
    const [editItem, setEditItem] = useState(null);

    useEffect(() => {
        fetchAccountsData();
    }, []);


    // SAFE FETCH FUNCTION
    async function safeFetch(url) {

        console.log("Calling URL:", url);

        const res = await fetch(url, {
            headers: {
                "Accept": "application/json",
                "ngrok-skip-browser-warning": "true"
            }
        });

        const text = await res.text();

        if (!res.ok) {
            throw new Error(text);
        }

        if (!text || text.startsWith("<")) {
            console.error("Invalid response:", text);
            throw new Error("Ngrok returned HTML instead of JSON");
        }

        return JSON.parse(text);
    }


    // FETCH ALL DATA
    async function fetchAccountsData() {

        try {

            const [allData, total, today] =
                await Promise.all([
                    safeFetch(`${BASE_URL}/all`),
                    safeFetch(`${BASE_URL}/total-collection`),
                    safeFetch(`${BASE_URL}/today-collection`)
                ]);

            const formatted = allData.map(item => ({
                id: item.id,
                company: item.companyName,
                amount: Number(item.amount),
                date: item.entryDate,
                srNo: item.srNo
            }));

            setCollections(formatted);
            setTotalCollection(total || 0);
            setTodayCollection(today || 0);

        } catch (error) {

            console.error("Accounts fetch error:", error);

        } finally {

            setLoading(false);

        }

    }


    // DELETE RECORD
    async function handleDelete(id) {

        if (!id) return;

        if (!confirm("Delete this record?")) return;

        try {

            const res = await fetch(`${BASE_URL}/${id}`, {
                method: "DELETE"
            });

            if (!res.ok) throw new Error();

            setCollections(prev =>
                prev.filter(item => item.id !== id)
            );

        } catch {

            alert("Delete failed");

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

            const res = await fetch(`${BASE_URL}/${editItem.id}`, {

                method: "PUT",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({
                    companyName: editItem.company,
                    amount: Number(editItem.amount),
                    entryDate: editItem.date,
                    srNo: editItem.srNo
                })

            });

            if (!res.ok) throw new Error();

            alert("Updated successfully");

            setEditItem(null);

            fetchAccountsData();

        } catch {

            alert("Update failed");

        }

    }


    // DATE FORMAT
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


    const filteredData = collections.filter(item =>
        item.company.toLowerCase().includes(search.toLowerCase())
    );


    if (loading)
        return <div className="p-6">Loading accounts...</div>;


    return (
        <div>

            {/* TITLE */}
            <h2 className="text-2xl font-semibold mb-6">
                Accounts
            </h2>


            {/* CARDS */}
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-6 mb-6">

                <div className="bg-white shadow rounded-xl p-6 flex justify-between">

                    <div>
                        <p>Total Collection</p>
                        <h3 className="text-3xl font-bold">
                            ₹ {totalCollection.toLocaleString()}
                        </h3>
                    </div>

                    <IndianRupee className="text-green-600"/>

                </div>


                <div className="bg-white shadow rounded-xl p-6 flex justify-between">

                    <div>
                        <p>Today Collection</p>
                        <h3 className="text-3xl font-bold">
                            ₹ {todayCollection.toLocaleString()}
                        </h3>
                    </div>

                    <IndianRupee className="text-blue-600"/>

                </div>

            </div>


            {/* SEARCH */}
            <div className="bg-white shadow rounded-xl p-4 mb-6">

                <div className="flex items-center gap-2">

                    <Search size={18}/>

                    <input
                        type="text"
                        placeholder="Search company..."
                        value={search}
                        onChange={(e) => setSearch(e.target.value)}
                        className="w-full outline-none"
                    />

                </div>

            </div>


            {/* LIST */}
            <div className="space-y-4">

                {filteredData.map(item => (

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
                                onClick={() => setEditItem(null)}
                                className="cursor-pointer"
                            />

                        </div>


                        <input
                            className="border w-full p-2 mb-3"
                            value={editItem.company}
                            onChange={(e) =>
                                setEditItem({...editItem, company: e.target.value})
                            }
                        />


                        <input
                            type="number"
                            className="border w-full p-2 mb-3"
                            value={editItem.amount}
                            onChange={(e) =>
                                setEditItem({...editItem, amount: e.target.value})
                            }
                        />


                        <input
                            type="date"
                            className="border w-full p-2 mb-3"
                            value={editItem.date}
                            onChange={(e) =>
                                setEditItem({...editItem, date: e.target.value})
                            }
                        />


                        <button
                            onClick={handleUpdate}
                            className="w-full text-white p-2 rounded"
                            style={{backgroundColor: "#25366a"}}
                        >
                            Update
                        </button>

                    </div>

                </div>

            )}

        </div>
    );

}
