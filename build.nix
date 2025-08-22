{
  stdenv,
  lib,
  jdk,
  ant,
  jre,
  makeWrapper,
}:
let
  fs = lib.fileset;
  sourceFiles = fs.intersection (fs.gitTracked ./.) (fs.union ./build.xml ./src);
in
fs.trace sourceFiles

stdenv.mkDerivation {
  pname = "voteflix";
  version = "0.2";
  src = fs.toSource {
    root = ./.;
    fileset = sourceFiles;
  };
  nativeBuildInputs = [ jdk ant makeWrapper ];
  buildPhase = "ant";
  installPhase = ''
    mkdir -p $out/bin $out/share/voteflix
    cp ./dist/VoteFlix.jar $out/share/voteflix/VoteFlix.jar
    makeWrapper ${jre}/bin/java $out/bin/VoteFlix --add-flags "-cp $out/share/voteflix/VoteFlix.jar voteflix.Main"
  '';
}
