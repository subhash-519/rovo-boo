import BASE_URL from "./api";


// Get dashboard stats (if you have this endpoint)
export async function getDashboardStats() {

    const response = await fetch(`${BASE_URL}/dashboard`);

    if (!response.ok)
        throw new Error("Failed to fetch dashboard stats");

    return await response.json();
}


// Get all collections
export async function getAllCollections() {

    const response = await fetch(`${BASE_URL}/all`);

    if (!response.ok)
        throw new Error("Failed to fetch collections");

    return await response.json();
}


// Upload scan image
export async function uploadScan(fileBlob) {

    const formData = new FormData();
    formData.append("file", fileBlob);

    const response = await fetch(`${BASE_URL}/scan`, {
        method: "POST",
        body: formData
    });

    if (!response.ok)
        throw new Error("Scan upload failed");

    return await response.text();
}


// Delete collection
export async function deleteCollection(id) {

    const response = await fetch(`${BASE_URL}/${id}`, {
        method: "DELETE"
    });

    if (!response.ok)
        throw new Error("Delete failed");

    return true;
}
