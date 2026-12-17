// Small field-guide illustrations for the offline demo catalog.
const plumage = {
  'Erithacus rubecula':['#f4e3bf','#786747','#e57839','#d6c6a9'],
  'Parus major':['#d7e8d0','#21363b','#f2ca46','#70844e'],
  'Pyrrhula pyrrhula':['#e6e2ec','#25323c','#d85f48','#8798a6'],
  'Anas platyrhynchos':['#d8e6e9','#115e56','#975639','#9a9c94'],
  'Ciconia ciconia':['#e6e9cf','#fff','#fff','#212d37']
};
export function portrait(name) {
  if (name === 'Alcedo atthis') return '<img class="portrait" src="bird.svg" alt="">';
  const [sky,cap,chest,wing] = plumage[name] || ['#e5eee7','#34635e','#aec1a7','#648584'];
  const stork = name === 'Ciconia ciconia';
  const duck = name === 'Anas platyrhynchos';
  return `<svg class="portrait" aria-hidden="true" viewBox="0 0 120 96" xmlns="http://www.w3.org/2000/svg">
    <rect width="120" height="96" fill="${sky}"/>
    <path d="M5 88L113 70" stroke="#75543e" stroke-width="4"/>
    <path d="M55 65l3 13m8-15 2 14" stroke="#8a6142" stroke-width="2"/>
    <path fill="${cap}" d="M44 54L9 77l42-8z"/>
    <ellipse cx="57" cy="55" rx="33" ry="18" fill="${chest}" transform="rotate(-16 57 55)"/>
    <path d="M78 52L74 ${stork?18:32}" stroke="${cap}" stroke-width="${stork?12:23}"/>
    <path fill="${wing}" d="M18 68Q60 23 72 44Q63 69 18 68Z"/>
    <path d="M38 61l20-10" stroke="#ffffff99" stroke-width="3"/>
    <g transform="translate(0 ${stork?-12:0})">
      <circle cx="75" cy="33" r="${stork?10:17}" fill="${cap}"/>
      <path d="M87 31l${stork?31:duck?22:14} 6-${stork?33:duck?23:15} 2" fill="${stork?'#c64126':duck?'#e6ab26':'#263336'}"/>
      ${name==='Parus major'?'<path d="M64 34q12-8 20 4-14 12-20-4" fill="white"/>':''}
      <circle cx="80" cy="29" r="3" fill="#121e21" stroke="#fff"/>
    </g>
  </svg>`;
}
