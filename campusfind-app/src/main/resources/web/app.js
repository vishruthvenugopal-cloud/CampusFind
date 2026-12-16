const itemsGrid = document.getElementById("itemsGrid");
const searchInput = document.getElementById("searchInput");
const heroSearchInput = document.getElementById("heroSearchInput");
const typeFilter = document.getElementById("typeFilter");
const zoneFilter = document.getElementById("zoneFilter");
const toast = document.getElementById("toast");
const claimModal = document.getElementById("claimModal");

function showToast(message, isError = false) {
  toast.textContent = message;
  toast.className = "toast " + (isError ? "error" : "success");
  setTimeout(() => toast.classList.add("hidden"), 4500);
}

async function loadStats() {
  const res = await fetch("/api/stats");
  const data = await res.json();
  document.getElementById("statTotal").textContent = data.total;
  document.getElementById("statLost").textContent = data.lost;
  document.getElementById("statFound").textContent = data.found;
  document.getElementById("statClaimed").textContent = data.claimed;
}

async function loadItems() {
  const params = new URLSearchParams({
    q: searchInput.value.trim(),
    type: typeFilter.value,
    zone: zoneFilter.value
  });
  const res = await fetch("/api/items?" + params.toString());
  const items = await res.json();

  if (items.length === 0) {
    itemsGrid.innerHTML = "<p>No items match your search.</p>";
    return;
  }

  itemsGrid.innerHTML = items.map(item => `
    <div class="item-card">
      <span class="badge ${item.itemType === "LOST" ? "badge-lost" : "badge-found"}">${item.itemType}</span>
      ${item.claimed ? '<span class="badge badge-claimed">CLAIMED</span>' : ""}
      <h3>${escapeHtml(item.itemName)}</h3>
      <p>${escapeHtml(item.description)}</p>
      <div class="item-meta">
        <div><strong>Zone:</strong> ${escapeHtml(item.zone)} | <strong>Location:</strong> ${escapeHtml(item.location)}</div>
        <div><strong>By:</strong> ${escapeHtml(item.studentName)} | <strong>Tags:</strong> ${escapeHtml(item.tags)}</div>
      </div>
      ${item.itemType === "FOUND" && !item.claimed
        ? `<button class="btn-primary" onclick="openClaimModal(${item.id}, '${escapeJs(item.itemName)}', '${escapeJs(item.verificationQuestion || "What is a distinguishing detail?")}')">Claim Item</button>`
        : ""}
    </div>
  `).join("");
}

function openClaimModal(id, name, question) {
  document.getElementById("claimItemId").value = id;
  document.getElementById("claimItemTitle").textContent = name;
  document.getElementById("claimQuestionText").textContent = "Verification Question: " + question;
  claimModal.classList.remove("hidden");
}

document.getElementById("closeModal").addEventListener("click", () => claimModal.classList.add("hidden"));

document.getElementById("heroSearchBtn").addEventListener("click", () => {
  searchInput.value = heroSearchInput.value;
  loadItems();
  document.getElementById("browse").scrollIntoView({ behavior: "smooth" });
});

document.getElementById("refreshBtn").addEventListener("click", () => { loadStats(); loadItems(); });
searchInput.addEventListener("input", loadItems);
typeFilter.addEventListener("change", loadItems);
zoneFilter.addEventListener("change", loadItems);

async function submitForm(form, url) {
  const btn = form.querySelector("button[type='submit']");
  if (btn) btn.disabled = true;
  try {
    const body = new URLSearchParams(new FormData(form));
    const res = await fetch(url, { method: "POST", body });
    const data = await res.json();
    if (!res.ok) {
      showToast(data.error || "Request failed", true);
      return false;
    }
    showToast(data.message);
    form.reset();
    await loadStats();
    await loadItems();
    return true;
  } catch (err) {
    showToast("Network error. Please try again.", true);
    return false;
  } finally {
    if (btn) btn.disabled = false;
  }
}

document.getElementById("lostForm").addEventListener("submit", e => {
  e.preventDefault();
  submitForm(e.target, "/api/items/lost");
});

document.getElementById("foundForm").addEventListener("submit", e => {
  e.preventDefault();
  submitForm(e.target, "/api/items/found");
});

document.getElementById("claimForm").addEventListener("submit", async e => {
  e.preventDefault();
  const ok = await submitForm(e.target, "/api/items/claim");
  if (ok) claimModal.classList.add("hidden");
});

function escapeHtml(s) {
  return String(s).replace(/[&<>"']/g, c => ({ "&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;" }[c]));
}
function escapeJs(s) {
  return String(s).replace(/\\/g, "\\\\").replace(/'/g, "\\'");
}

loadStats();
loadItems();
