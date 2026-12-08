package com.skillgap.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillgap.dao.SkillAliasRepository;
import com.skillgap.dao.SkillRepository;
import com.skillgap.entity.Skill;
import com.skillgap.entity.SkillAlias;

@ExtendWith(MockitoExtension.class)
public class SkillDictionaryLoaderTest {

    private static final String DEFAULT_DICT_PATH = "/skillsDict.json";

    private SkillDictionaryLoader skillDictionaryLoader;
    private ObjectMapper objectMapper;

    @Mock 
    private SkillAliasRepository skillAliasRepository;

    @Mock
    private SkillRepository skillRepository;

    @Captor
    private ArgumentCaptor<List<Skill>> skillsCaptor;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        skillDictionaryLoader = new SkillDictionaryLoader(
            objectMapper, 
            skillAliasRepository, 
            skillRepository,
            DEFAULT_DICT_PATH
        );
    }

    private SkillAlias createSkillAlias(String aliasName, String skillOfficialName) {
        Skill skill = new Skill(skillOfficialName);
        SkillAlias skillAlias = new SkillAlias();
        skillAlias.setAlias(aliasName);
        skillAlias.setSkill(skill);
        return skillAlias;
    }

    @Test
    @DisplayName("Should load from JSON and populate normalized dictionary on init when repository is empty")
    void shouldLoadDictionaryOnInitWhenEmpty() {
        // Given
        when(skillRepository.count()).thenReturn(Long.valueOf(0L));
        
        when(skillAliasRepository.findAllWithSkill()).thenReturn(List.of(
            createSkillAlias("java", "Java"),
            createSkillAlias("JS", "JavaScript")
        ));

        // When
        skillDictionaryLoader.init();

        // Then
        Map<String, String> dict = skillDictionaryLoader.getDictionary();
        assertThat(dict)
                    .containsEntry("java", "Java")
                    .containsEntry("js", "JavaScript");

        verify(skillRepository).count();
        verify(skillRepository).saveAll(any());
        verify(skillAliasRepository).findAllWithSkill();
    }

    @Test
    @DisplayName("Should skip JSON import on init when skills already exist in repository")
    void shouldSkipJsonImportWhenSkillsExist() {
        // Given
        when(skillRepository.count()).thenReturn(Long.valueOf(10L));
        
        // When
        skillDictionaryLoader.init();

        // Then
        verify(skillRepository).count();
        verify(skillRepository, never()).saveAll(any());
        verify(skillAliasRepository).findAllWithSkill();
    }

    @Test
    @DisplayName("Should build skills with aliases from JSON and save them via repository")
    void shouldLoadSkillsFromJsonfile() {
        // When
        skillDictionaryLoader.loadFromJson();

        // Then
        verify(skillRepository).saveAll(skillsCaptor.capture());
        List<Skill> savedSkills = skillsCaptor.getValue();

        assertThat(savedSkills).hasSize(2);
        assertThat(savedSkills)
                        .extracting(Skill::getName)
                        .containsExactlyInAnyOrder("Java", "Python");
    }

    @Test
    @DisplayName("Should normalize alias to lowercase")
    void shouldNormalizeAliasToLowercase() {
        // Given
        when(skillAliasRepository.findAllWithSkill()).thenReturn(List.of(
                createSkillAlias("PYTHON3", "Python"),
                createSkillAlias("Py", "Python")
        ));

        // When
        Map<String, String> result = skillDictionaryLoader.loadAndNormalize();

        // Then
        assertThat(result)
                .containsEntry("python3", "Python")
                .containsEntry("py", "Python")
                .doesNotContainKey("PYTHON3");                       
    }

    @Test
    @DisplayName("Should handle case when file to import is missing")
    void shouldHandleMissingFile() throws Exception {
        // Given
        SkillDictionaryLoader loaderWithMissingFile = new SkillDictionaryLoader(
            objectMapper, 
            skillAliasRepository, 
            skillRepository, 
            "/non-existent-file.json"
        );
        when(skillRepository.count()).thenReturn(0L);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            loaderWithMissingFile.init();
        });

        assertThat(exception.getMessage()).isEqualTo("Failed to read JSON file");
        assertThat(exception.getCause())
            .isInstanceOf(RuntimeException.class)
            .hasMessage("/non-existent-file.json not found in resources!");
        verify(skillRepository, never()).saveAll(any());
    }

    @Test
    @DisplayName("Should handle empty JSON dictionary")
    void shouldHandleEmptyDictionary() throws Exception {
        // Given
        ObjectMapper mockMapper = mock(ObjectMapper.class);
        SkillDictionaryLoader loaderWithEmptyDict = new SkillDictionaryLoader(
            mockMapper, 
            skillAliasRepository, 
            skillRepository, 
            DEFAULT_DICT_PATH
        );

        when(mockMapper.readValue(any(InputStream.class), any(TypeReference.class)))
                            .thenReturn(new HashMap<>());
        
        // When
        loaderWithEmptyDict.init();

        // Then
        assertThat(loaderWithEmptyDict.getDictionary()).isEmpty();
        verify(skillRepository).saveAll(List.of());
    }
}
