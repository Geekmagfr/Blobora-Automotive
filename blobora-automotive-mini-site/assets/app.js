const log = document.getElementById('eventLog');
const labels = {
  door: 'DOOR_DRIVER_OPEN',
  hazard: 'HAZARD_ON',
  brake: 'BRAKE_ON',
  engine: 'ENGINE_STARTED'
};
document.querySelectorAll('[data-demo]').forEach(btn => {
  btn.addEventListener('click', () => {
    const event = labels[btn.dataset.demo];
    const now = new Date().toLocaleTimeString('fr-FR', {hour12:false});
    const line = document.createElement('div');
    line.innerHTML = `<span>${now}</span> ${event}`;
    log.appendChild(line);
    while (log.children.length > 4) log.removeChild(log.firstChild);
  });
});

const observer = new IntersectionObserver(entries => {
  entries.forEach(entry => {
    if (entry.isIntersecting) entry.target.classList.add('visible');
  });
}, {threshold:.08});
document.querySelectorAll('.feature,.milestone,.terminal,.sim-ui').forEach(el => observer.observe(el));
