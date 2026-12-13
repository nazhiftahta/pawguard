document.addEventListener('DOMContentLoaded', () => {
  const species = document.querySelector('#species');
  const groups = document.querySelectorAll('[data-species]');
  const updateFields = () => groups.forEach(group => {
    const active = group.dataset.species === species.value;
    group.classList.toggle('active', active);
    group.querySelectorAll('input,select').forEach(field => field.disabled = !active);
  });
  species.addEventListener('change', updateFields);
  updateFields();
  document.querySelectorAll('[data-confirm]').forEach(form => form.addEventListener('submit', event => {
    if (!window.confirm(form.dataset.confirm)) event.preventDefault();
  }));
});
