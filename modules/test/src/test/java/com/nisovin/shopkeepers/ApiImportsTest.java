package com.nisovin.shopkeepers;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.util.java.Unsafe;

/**
 * Checks that the main and test modules do not import Shopkeepers API types that have a BlaCommons
 * counterpart with the same simple name.
 * <p>
 * Inside these modules, the library types are used internally, and these API types are referenced
 * by their fully qualified names.
 * <p>
 * Wildcard imports of API packages and types (including static imports) are not allowed either,
 * since they could also import such API types.
 */
public class ApiImportsTest {

	private static final List<String> SOURCE_FOLDERS = List.of(
			"modules/main/src/main/java",
			"modules/test/src/test/java"
	);
	private static final String BLACOMMONS_JAR_PREFIX = "blacommons-";
	private static final String BLACOMMONS_PATH = "de/blablubbabc/commons/";
	private static final Pattern API_IMPORT = Pattern.compile(
			"^import (?:static )?(?<qualifiedName>com\\.nisovin\\.shopkeepers\\.api\\."
					+ "[\\w.]*?(?<typeName>\\w+|\\*));",
			Pattern.MULTILINE
	);

	@Test
	public void testNoForbiddenApiImports() throws Exception {
		Path projectRoot = findProjectRoot();
		Assert.assertNotNull("Could not find the project root", projectRoot);
		assert projectRoot != null;

		Set<String> blaCommonsTypes = getTypeNames(BLACOMMONS_JAR_PREFIX, BLACOMMONS_PATH);
		Assert.assertFalse(
				"Could not find the BlaCommons classes on the classpath",
				blaCommonsTypes.isEmpty()
		);

		List<String> violations = new ArrayList<>();
		for (String sourceFolder : SOURCE_FOLDERS) {
			Path sources = projectRoot.resolve(sourceFolder);
			addViolations(violations, projectRoot, sources, blaCommonsTypes);
		}

		// Sort for consistent error message output:
		Collections.sort(violations);

		Assert.assertTrue(
				"Found wildcard API imports or imports of API types that have a BlaCommons"
						+ " counterpart. Reference these API types by their fully qualified names"
						+ " instead:\n"
						+ String.join("\n", violations),
				violations.isEmpty()
		);
	}

	// Searches the working directory and its parent directories for the directory that contains
	// all source folders.
	private static @Nullable Path findProjectRoot() {
		Path directory = Paths.get("").toAbsolutePath();
		while (directory != null) {
			Path current = directory;
			if (SOURCE_FOLDERS.stream().allMatch(path -> Files.isDirectory(current.resolve(path)))) {
				return directory;
			}
			directory = directory.getParent();
		}
		return null;
	}

	private static void addViolations(
			List<String> violations,
			Path projectRoot,
			Path sources,
			Set<String> blaCommonsTypes
	) throws IOException {
		try (Stream<Path> files = Files.walk(sources)) {
			for (Path file : (Iterable<Path>) files::iterator) {
				if (!file.toString().endsWith(".java")) {
					continue;
				}

				String source = Files.readString(file, StandardCharsets.UTF_8);
				Matcher matcher = API_IMPORT.matcher(source);
				while (matcher.find()) {
					String typeName = Unsafe.assertNonNull(matcher.group("typeName"));
					if (!typeName.equals("*") && !blaCommonsTypes.contains(typeName)) {
						continue;
					}

					violations.add(
							projectRoot.relativize(file) + ": " + matcher.group("qualifiedName")
					);
				}
			}
		}
	}

	// The simple names of the top-level classes in the given package and its subpackages (e.g.
	// "com/example/") on the classpath. Only searches the classpath directories and the jars whose
	// file name starts with the given prefix.
	private static Set<String> getTypeNames(String jarNamePrefix, String packagePath)
			throws IOException, URISyntaxException {
		Set<String> typeNames = new HashSet<>();
		// We search the classpath via the classloader instead of the "java.class.path" property:
		// The latter might not list the actual classpath entries, e.g. if the launcher passes them
		// indirectly via a manifest jar to avoid command line length limits.
		ClassLoader classLoader = ApiImportsTest.class.getClassLoader();
		assert classLoader != null;

		// Search classpath directories that contain the package:
		Enumeration<URL> directories = classLoader.getResources(packagePath);
		while (directories.hasMoreElements()) {
			URI uri = directories.nextElement().toURI();
			if (uri.getScheme().equals("file")) {
				addTypeNames(typeNames, Paths.get(uri));
			}
		}

		// Search jar file classpath entries by searching for the jar manifest file:
		// Unlike getResources(packagePath), this also works for jar files that do not store folder
		// entries.
		Enumeration<URL> manifests = classLoader.getResources("META-INF/MANIFEST.MF");
		while (manifests.hasMoreElements()) {
			URI uri = manifests.nextElement().toURI();
			if (!uri.getScheme().equals("jar")) {
				continue;
			}

			// Format: "jar:<jar file URI>!/<path inside the jar>"
			String jarUriSpec = uri.getRawSchemeSpecificPart();
			Path jarPath = Paths.get(new URI(jarUriSpec.substring(0, jarUriSpec.indexOf("!/"))));
			Path fileNamePath = jarPath.getFileName();
			if (fileNamePath == null || !fileNamePath.toString().startsWith(jarNamePrefix)) {
				continue;
			}

			// Unlike FileSystems.newFileSystem(URI, Map), this does not register the file system
			// globally, which would fail if another file system for the same jar is already open:
			try (FileSystem jarFileSystem = FileSystems.newFileSystem(jarPath)) {
				addTypeNames(typeNames, jarFileSystem.getPath(packagePath));
			}
		}
		return typeNames;
	}

	private static void addTypeNames(Set<String> typeNames, Path directory) throws IOException {
		if (!Files.isDirectory(directory)) {
			return;
		}

		try (Stream<Path> files = Files.walk(directory)) {
			files.forEach(file -> addTypeName(typeNames, file));
		}
	}

	private static void addTypeName(Set<String> typeNames, Path file) {
		Path fileNamePath = file.getFileName();
		if (fileNamePath == null) {
			return;
		}

		String fileName = fileNamePath.toString();
		if (!fileName.endsWith(".class")) {
			return;
		}

		String typeName = fileName.substring(0, fileName.length() - ".class".length());

		// Skip nested classes and package infos:
		if (typeName.contains("$") || typeName.equals("package-info")) {
			return;
		}

		typeNames.add(typeName);
	}
}
