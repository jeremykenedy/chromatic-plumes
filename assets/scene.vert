attribute vec2 grid;
varying highp vec2 uv;
void main() {
    uv = grid;
    gl_Position = vec4(2.0 * grid - 1.0, 0.0, 1.0);
}
