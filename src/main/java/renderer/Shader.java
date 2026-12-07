package renderer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import static org.lwjgl.opengl.GL11.GL_FALSE;
import static org.lwjgl.opengl.GL20.*;

public class Shader {

    private String vertexSource;
    private String fragmentSource;
    private String filePath;

    private int shaderProgramID;

    public Shader(String filePath) {

        this.filePath = filePath;

        try {

            String source = new String(Files.readAllBytes(Paths.get(filePath)));
            List<String> splitString = source.lines().toList();

            String currentShader = "none";
            StringBuilder vertexBuilder = new StringBuilder();
            StringBuilder fragmentBuilder = new StringBuilder();

            for (String s : splitString) {
                if (s.startsWith("#type vertex")) {
                    currentShader = "VERTEX_SHADER";
                    continue;
                }
                if (s.startsWith("#type fragment")) {
                    currentShader = "FRAGMENT_SHADER";
                    continue;
                }

                if (currentShader.equals("VERTEX_SHADER")) vertexBuilder.append(s).append("\n");
                if (currentShader.equals("FRAGMENT_SHADER")) fragmentBuilder.append(s).append("\n");
            }

            vertexSource = vertexBuilder.toString();
            fragmentSource = fragmentBuilder.toString();

            System.out.println(vertexSource);
            System.out.println(fragmentSource);
        } catch (IOException e) {

            e.printStackTrace();
            assert false : "Error: Could not open file for shader: '" + filePath + "'";
        }
    }

    public void compile() {

        int vertexId, fragmentId;

        vertexId = glCreateShader(GL_VERTEX_SHADER);
        glShaderSource(vertexId, vertexSource);
        glCompileShader(vertexId);
        int success = glGetShaderi(vertexId, GL_COMPILE_STATUS);
        if (success == GL_FALSE) {
            int length = glGetShaderi(vertexId, GL_INFO_LOG_LENGTH);
            System.out.println("ERRO: '" + filePath + "'\n\tVertex shader compilation failed.");
            System.out.println(glGetShaderInfoLog(vertexId, length));
            assert false : "";
        } else {
            System.out.println("SUCCESS: '" + filePath + "'\n\tVertex shader compilation succeeded.");
        }

        fragmentId = glCreateShader(GL_FRAGMENT_SHADER);
        glShaderSource(fragmentId, fragmentSource);
        glCompileShader(fragmentId);
        success = glGetShaderi(fragmentId, GL_COMPILE_STATUS);
        if (success == GL_FALSE) {
            int length = glGetShaderi(fragmentId, GL_INFO_LOG_LENGTH);
            System.out.println("ERRO: '" + filePath + "'\n\tFragment shader compilation failed.");
            System.out.println(glGetShaderInfoLog(fragmentId, length));
            assert false : "";
        } else {
            System.out.println("SUCCESS: '" + filePath + "'\n\tFragment shader compilation succeeded.");
        }

        shaderProgramID = glCreateProgram();
        glAttachShader(shaderProgramID, vertexId);
        glAttachShader(shaderProgramID, fragmentId);
        glLinkProgram(shaderProgramID);

        success = glGetProgrami(shaderProgramID, GL_LINK_STATUS);
        if (success == GL_FALSE) {
            int length = glGetProgrami(shaderProgramID, GL_INFO_LOG_LENGTH);
            System.out.println("ERRO: 'defaultShader.glsl'\n\tLinking of shaders failed.");
            System.out.println(glGetProgramInfoLog(fragmentId, length));
        } else {
            System.out.println("SUCCESS: 'defaultShader.glsl'\n\tLinking of shaders succeeded.");
        }
    }

    public void use() {

        glUseProgram(shaderProgramID);
    }

    public void detach() {

        glUseProgram(0);
    }
}
