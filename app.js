const audio = document.getElementById("audio");
const cover = document.getElementById("cover");
const title = document.getElementById("title");
const artist = document.getElementById("artist");
const playBtn = document.getElementById("playBtn");
const progress = document.getElementById("progress");
const progressContainer = document.getElementById("progressContainer");
const volume = document.getElementById("volume");
const playlistDiv = document.getElementById("playlist");

let index = 0;
let isPlaying = false;

const songs = [
  {name:"Ishq Bulava", artist:"Pritam", src:"song1.mp3", img:"artist1.jpg"},
  {name:"Powerhouse", artist:"Anirudh", src:"song2.mp3", img:"artist2.jpg"},
  {name:"Hanuman Chalisa", artist:"Gulshan Kumar", src:"song3.mp3", img:"artist3.jpg"},
];

function loadSong(i){
  const s = songs[i];
  title.innerText = s.name;
  artist.innerText = s.artist;
  cover.src = "images/"+s.img;
  audio.src = "songs/"+s.src;
  updatePlaylist();
}

function playPause(){
  if(isPlaying){
    audio.pause();
    playBtn.innerHTML = `<i class="fa fa-play"></i>`;
  }else{
    audio.play();
    playBtn.innerHTML = `<i class="fa fa-pause"></i>`;
  }
  isPlaying = !isPlaying;
}

playBtn.addEventListener("click", playPause);

function nextSong(){
  index = (index+1)%songs.length;
  loadSong(index);
  audio.play();
}

function prevSong(){
  index = (index-1+songs.length)%songs.length;
  loadSong(index);
  audio.play();
}

audio.addEventListener("timeupdate", ()=>{
  progress.style.width = (audio.currentTime/audio.duration)*100+"%";
});

progressContainer.addEventListener("click",(e)=>{
  audio.currentTime = (e.offsetX / progressContainer.clientWidth) * audio.duration;
});

volume.addEventListener("input",()=>{
  audio.volume = volume.value;
});

function updatePlaylist(){
  playlistDiv.innerHTML="";
  songs.forEach((s,i)=>{
    const div=document.createElement("div");
    div.innerText=s.name;
    if(i===index) div.classList.add("active");
    div.onclick=()=>{
      index=i;
      loadSong(index);
      audio.play();
    }
    playlistDiv.appendChild(div);
  })
}

audio.addEventListener("ended", nextSong);

loadSong(index);
