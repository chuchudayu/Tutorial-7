package templatesTutorial;

import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.runtime.RuntimeConstants;
import org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader;

import java.beans.XMLDecoder;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class PrintInvitations {

    public static void main(String[] args) throws Exception {

        /* 1. 用 XMLDecoder 把 friends.xml -> List<Person> */
        List<Person> people;
        try (XMLDecoder dec = new XMLDecoder(
                Files.newInputStream(Paths.get("friends.xml")))) {
            people = (List<Person>) dec.readObject();
        }

        /* 2. 初始化 Velocity */
        VelocityEngine ve = new VelocityEngine();
        ve.setProperty(RuntimeConstants.RESOURCE_LOADER, "classpath");
        ve.setProperty("classpath.resource.loader.class", ClasspathResourceLoader.class.getName());
        ve.init();

        /* 3. 加载模板文件（放在 resources/templatesTutorial/invitation.vm） */
        Template t = ve.getTemplate("templatesTutorial/invitation.vm");

        /* 4. 合并并写出到 invitations.html */
        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(
                        new FileOutputStream("invitations.html"), StandardCharsets.UTF_8))) {

            for (Person p : people) {
                VelocityContext ctx = new VelocityContext();
                ctx.put("person", p);
                t.merge(ctx, writer);
                writer.write("\n<hr/>\n");   // HTML 分页线
            }
        }
        System.out.println("共生成 " + people.size() + " 份邀请，见 invitations.html");
    }
}