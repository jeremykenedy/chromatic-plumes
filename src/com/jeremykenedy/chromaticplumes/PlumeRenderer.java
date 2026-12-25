package com.jeremykenedy.chromaticplumes;

import static android.opengl.GLES20.*;

import android.content.Context;
import android.opengl.GLSurfaceView;
import java.io.*;
import java.nio.*;
import java.util.Random;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

final class PlumeRenderer implements GLSurfaceView.Renderer {
  private final Context context;
  private final PlumeOptions options;
  volatile float seconds;
  private int program, width, height;
  private FloatBuffer vertices;
  private static final int W = 640, H = 360;
  private int update, correct, current;
  private final int[] framebuffers = new int[2], states = new int[2];
  private float simulated;

  private void step(int pass, float t, float dt) {
    glUseProgram(pass);
    glUniform1f(glGetUniformLocation(pass, "time"), t);
    glUniform1f(glGetUniformLocation(pass, "dt"), dt);
    glBindTexture(GL_TEXTURE_2D, states[current]);
    current = 1 - current;
    glBindFramebuffer(GL_FRAMEBUFFER, framebuffers[current]);
    glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
  }

  PlumeRenderer(Context context, PlumeOptions options) {
    this.context = context;
    this.options = options;
  }

  private int shader(int type, String file) {
    try (InputStream stream = context.getAssets().open(file)) {
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      byte[] chunk = new byte[4096];
      for (int n; (n = stream.read(chunk)) != -1; ) bytes.write(chunk, 0, n);
      int shader = glCreateShader(type);
      glShaderSource(shader, bytes.toString("UTF-8"));
      glCompileShader(shader);
      int[] status = new int[1];
      glGetShaderiv(shader, GL_COMPILE_STATUS, status, 0);
      if (status[0] == 0) throw new IllegalStateException(file + " " + glGetShaderInfoLog(shader));
      return shader;
    } catch (IOException e) {
      throw new IllegalStateException(file, e);
    }
  }

  private int link(String fragment) {
    int p = glCreateProgram();
    int vs = shader(GL_VERTEX_SHADER, "scene.vert"), fs = shader(GL_FRAGMENT_SHADER, fragment);
    glAttachShader(p, vs);
    glAttachShader(p, fs);
    glBindAttribLocation(p, 0, "grid");
    glLinkProgram(p);
    glDeleteShader(vs);
    glDeleteShader(fs);
    int[] status = new int[1];
    glGetProgramiv(p, GL_LINK_STATUS, status, 0);
    if (status[0] == 0) throw new IllegalStateException(glGetProgramInfoLog(p));
    glUseProgram(p);
    glUniform1f(glGetUniformLocation(p, "intensity"), options.brightness);
    glUniform1f(glGetUniformLocation(p, "density"), options.density);
    glUniform1f(glGetUniformLocation(p, "palette"), options.palette);
    return p;
  }

  @Override
  public void onSurfaceCreated(GL10 gl, EGLConfig config) {
    program = link("scene.frag");
    glEnableVertexAttribArray(0);
    glClearColor(.003f, .005f, .014f, 1);
    vertices = ByteBuffer.allocateDirect(32).order(ByteOrder.nativeOrder()).asFloatBuffer();
    vertices.put(new float[] {0, 0, 1, 0, 0, 1, 1, 1}).position(0);
    int[] texture = new int[1];
    glGenTextures(1, texture, 0);
    glActiveTexture(GL_TEXTURE0);
    glBindTexture(GL_TEXTURE_2D, texture[0]);
    byte[] noise = new byte[512 * 512 * 4];
    new Random(4137).nextBytes(noise);
    ByteBuffer data = ByteBuffer.allocateDirect(noise.length);
    data.put(noise).rewind();
    glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA, 512, 512, 0, GL_RGBA, GL_UNSIGNED_BYTE, data);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
    update = link("advect.frag");
    correct = link("project.frag");
    for (int pass : new int[] {program, update, correct}) {
      glUseProgram(pass);
      glUniform1i(glGetUniformLocation(pass, "state"), 1);
    }
    glActiveTexture(GL_TEXTURE1);
    glGenFramebuffers(2, framebuffers, 0);
    glGenTextures(2, states, 0);
    for (int i = 0; i < 2; i++) {
      glBindTexture(GL_TEXTURE_2D, states[i]);
      glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA, W, H, 0, GL_RGBA, GL_UNSIGNED_BYTE, null);
      glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
      glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
      glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
      glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
      glBindFramebuffer(GL_FRAMEBUFFER, framebuffers[i]);
      glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, states[i], 0);
      if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE)
        throw new IllegalStateException("Missing fluid buffer");
      glClearColor(128f / 255, 128f / 255, 0, 0);
      glClear(GL_COLOR_BUFFER_BIT);
    }
    glBindFramebuffer(GL_FRAMEBUFFER, 0);
    simulated = -1;
  }

  @Override
  public void onSurfaceChanged(GL10 gl, int w, int h) {
    width = w;
    height = h;
    glViewport(0, 0, w, h);
    glUseProgram(program);
    glUniform1f(glGetUniformLocation(program, "aspect"), (float) w / h);
  }

  @Override
  public void onDrawFrame(GL10 gl) {
    float t = seconds * options.speed;
    glVertexAttribPointer(0, 2, GL_FLOAT, false, 0, vertices);
    glViewport(0, 0, W, H);
    if (simulated < 0) {
      step(update, t, 0);
      simulated = t;
    }
    float dt = Math.min(.07f, t - simulated);
    simulated = t;
    step(update, t, Math.max(.001f, dt));
    for (int i = 0; i < 3; i++) step(correct, t, 0);
    glBindFramebuffer(GL_FRAMEBUFFER, 0);
    glViewport(0, 0, width, height);
    glBindTexture(GL_TEXTURE_2D, states[current]);
    glUseProgram(program);
    glUniform1f(glGetUniformLocation(program, "time"), t);
    glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
  }
}
