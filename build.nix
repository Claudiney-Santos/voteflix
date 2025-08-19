{ stdenv, lib }:
let
  fs = lib.fileset;
  sourceFiles = fs.gitTracked ./.;
in

fs.trace sourceFiles

stdenv.mkDerivation {
  name = "voteflix";
  src = fs.toSource {
    root = ./src;
    fileset = sourceFiles;
  };
  nativeBuildInputs = [ jdk ant ];
  buildPhase = "ant";
}
