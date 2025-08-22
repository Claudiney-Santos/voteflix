{
  stdenv,
  lib,
  jdk,
  ant,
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
  nativeBuildInputs = [ jdk ant ];
  buildPhase = "ant";
  installPhase = ''
    mkdir -p $out/bin
    cp ./dist/VoteFlix.jar $out/bin/VoteFlix.jar
  '';
}
