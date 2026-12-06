(() => {
  "use strict";
  const root = document.getElementById("pet-naming");
  if (!root) return;
  const byId = id => document.getElementById("naming-" + id);
  const pet = byId("pet"), preference = byId("preference"), name = byId("name");
  const styles = byId("styles"), generate = byId("generate"), status = byId("status");
  const results = byId("results"), summary = byId("summary"), values = byId("values");
  const photo = byId("photo"), description = byId("description");
  const choices = [...styles.querySelectorAll("input")];
  const states = new Map([...pet.options].map(option => [option.value, {
    preference: "", styles: [], name: "", results: [], history: [], pending: false, error: ""
  }]));
  if (!states.size) { root.hidden = true; return; }
  const state = () => states.get(pet.value);
  const valid = value => {
    const n = value.trim().normalize("NFKC");
    return n === "" || (n.length <= 60 && /^[\p{L}\p{M}\p{N}][\p{L}\p{M}\p{N} '\-]{0,59}$/u.test(n));
  };
  function updateValues() {
    values.replaceChildren();
    let count = 0;
    states.forEach((s, key) => {
      if (s.name.trim() && valid(s.name)) {
        const input = document.createElement("input");
        input.type = "hidden";
        input.name = "petNames[" + key + "]";
        input.value = s.name.trim().normalize("NFKC");
        values.append(input);
        count++;
      }
    });
    summary.textContent = count + " of " + states.size + (states.size === 1 ? " pet named" : " pets named");
    byId("progress").max = states.size;
    byId("progress").value = count;
    name.classList.toggle("has-name", !!state().name.trim() && valid(state().name));
    byId("clear").disabled = !state().name;
  }
  function updateSelected() {
    const chosen = state().name.trim().normalize("NFKC");
    results.querySelectorAll(".pet-naming-candidate").forEach(button => {
      button.setAttribute("aria-pressed", String(button.dataset.name === chosen));
    });
  }
  function showResults() {
    results.replaceChildren();
    if (state().results.length) {
      const heading = document.createElement("h3");
      heading.textContent = "A few names to fall in love with";
      results.append(heading);
    }
    state().results.forEach(candidate => {
      const button = document.createElement("button");
      button.type = "button";
      button.className = "pet-naming-candidate";
      button.dataset.name = candidate.name;
      const title = document.createElement("strong");
      title.textContent = candidate.name;
      const reason = document.createElement("span");
      reason.className = "pet-naming-reason";
      reason.textContent = candidate.reason;
      const check = document.createElement("span");
      check.className = "pet-naming-check";
      check.setAttribute("aria-hidden", "true");
      check.textContent = "\u2713";
      button.append(title, reason, check);
      button.addEventListener("click", () => {
        state().name = candidate.name;
        name.value = candidate.name;
        updateSelected();
        updateValues();
      });
      results.append(button);
    });
    updateSelected();
  }
  function render() {
    const s = state();
    preference.value = s.preference;
    name.value = s.name;
    choices.forEach(c => c.checked = s.styles.includes(c.value));
    styles.hidden = !!s.preference.trim();
    const option = pet.selectedOptions[0];
    photo.hidden = !option.dataset.image;
    byId("placeholder").hidden = !!option.dataset.image;
    if (option.dataset.image) photo.src = option.dataset.image;
    else photo.removeAttribute("src");
    byId("breed").textContent = option.dataset.breed || "Your new companion";
    description.textContent = (option.dataset.description || "").trim();
    description.hidden = !description.textContent;
    generate.disabled = s.pending;
    generate.setAttribute("aria-busy", String(s.pending));
    generate.textContent = s.pending ? "Finding the perfect names..." : (s.history.length ? "Generate New Names" : "Generate Names");
    status.textContent = s.pending ? "Generating names..." : s.error;
    showResults();
    updateValues();
  }
  pet.addEventListener("change", render);
  preference.addEventListener("input", () => {
    state().preference = preference.value;
    styles.hidden = !!preference.value.trim();
  });
  choices.forEach(c => c.addEventListener("change", () => {
    state().styles = choices.filter(x => x.checked).map(x => x.value);
  }));
  name.addEventListener("input", () => {
    state().name = name.value;
    status.textContent = valid(name.value) ? "" : "Use letters, numbers, spaces, apostrophes or hyphens (60 characters maximum).";
    updateSelected();
    updateValues();
  });
  byId("clear").addEventListener("click", () => {
    state().name = "";
    name.value = "";
    updateSelected();
    updateValues();
    name.focus();
  });
  photo.addEventListener("error", () => {
    photo.hidden = true;
    byId("placeholder").hidden = false;
  });
  generate.addEventListener("click", async () => {
    const key = pet.value, s = state();
    if (s.pending) return;
    const [line, index] = key.split(":").map(Number);
    s.pending = true;
    s.error = "";
    render();
    try {
      const response = await fetch(root.dataset.endpoint, {
        method: "POST", credentials: "same-origin", headers: {"Content-Type": "application/json"},
        body: JSON.stringify({token: root.dataset.token, line, index, preference: s.preference,
          styles: s.preference.trim() ? [] : s.styles, excluded: s.history.slice(-100)})
      });
      const data = await response.json();
      if (!response.ok) throw new Error(data.error || "Name suggestions are unavailable.");
      s.results = Array.isArray(data.names) ? data.names : [];
      s.history = [...new Set([...s.history, ...s.results.map(c => c.name)])].slice(-100);
      if (!s.results.length) s.error = "No new suggestions. Try another preference or enter a name.";
    } catch (error) {
      s.error = "Name suggestions are unavailable. You can enter a name or continue without one.";
    } finally {
      s.pending = false;
      if (pet.value === key) render();
    }
  });
  root.closest("form").addEventListener("submit", event => {
    for (const [key, s] of states) {
      if (!valid(s.name)) {
        event.preventDefault();
        pet.value = key;
        render();
        status.textContent = "Please correct or clear the pet name before confirming.";
        name.focus();
        return;
      }
    }
    updateValues();
  });
  render();
})();
