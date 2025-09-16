package org.springframework.samples.petclinic.dinosaur;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test class for {@link DinosaurController}
 */
@WebMvcTest(DinosaurController.class)
@DisabledInNativeImage
@DisabledInAotMode
class DinosaurControllerTests {

	private static final int TEST_DINOSAUR_ID = 1;

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private DinosaurRepository dinosaurs;

	private Dinosaur trex() {
		Dinosaur trex = new Dinosaur();
		trex.setId(TEST_DINOSAUR_ID);
		trex.setName("T-Rex");
		trex.setSpecies("Theropoda");
		trex.setSex("Male");
		trex.setCountryOfOrigin("USA");
		trex.setNumberOfScales(2000);
		return trex;
	}

	@BeforeEach
	void setup() {
		Dinosaur trex = trex();
		given(this.dinosaurs.findByNameStartingWith(eq("T-Rex"), any(Pageable.class)))
			.willReturn(new PageImpl<>(List.of(trex)));

		given(this.dinosaurs.findById(TEST_DINOSAUR_ID)).willReturn(Optional.of(trex));
	}

	@Test
	void testInitCreationForm() throws Exception {
		mockMvc.perform(get("/dinosaurs/new"))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("dinosaur"))
			.andExpect(view().name("dinosaurs/createOrUpdateDinosaurForm"));
	}

	@Test
	void testProcessCreationFormSuccess() throws Exception {
		mockMvc
			.perform(post("/dinosaurs/new").param("name", "Velociraptor")
				.param("species", "Dromaeosauridae")
				.param("sex", "Female")
				.param("countryOfOrigin", "Mongolia")
				.param("numberOfScales", "1500"))
			.andExpect(status().is3xxRedirection());
	}

	@Test
	void testProcessCreationFormHasErrors() throws Exception {
		mockMvc.perform(post("/dinosaurs/new").param("name", "Velociraptor").param("species", "Dromaeosauridae"))
			.andExpect(status().isOk())
			.andExpect(model().attributeHasErrors("dinosaur"))
			.andExpect(model().attributeHasFieldErrors("dinosaur", "sex"))
			.andExpect(model().attributeHasFieldErrors("dinosaur", "countryOfOrigin"))
			.andExpect(model().attributeHasFieldErrors("dinosaur", "numberOfScales"))
			.andExpect(view().name("dinosaurs/createOrUpdateDinosaurForm"));
	}

	@Test
	void testInitFindForm() throws Exception {
		mockMvc.perform(get("/dinosaurs/find"))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("dinosaur"))
			.andExpect(view().name("dinosaurs/findDinosaurs"));
	}

	@Test
	void testProcessFindFormSuccess() throws Exception {
		Page<Dinosaur> tasks = new PageImpl<>(List.of(trex(), new Dinosaur()));
		when(this.dinosaurs.findByNameStartingWith(anyString(), any(Pageable.class))).thenReturn(tasks);
		mockMvc.perform(get("/dinosaurs?page=1"))
			.andExpect(status().isOk())
			.andExpect(view().name("dinosaurs/dinosaursList"));
	}

	@Test
	void testProcessFindFormByName() throws Exception {
		Page<Dinosaur> tasks = new PageImpl<>(List.of(trex()));
		when(this.dinosaurs.findByNameStartingWith(eq("T-Rex"), any(Pageable.class))).thenReturn(tasks);
		mockMvc.perform(get("/dinosaurs?page=1").param("name", "T-Rex"))
			.andExpect(status().is3xxRedirection())
			.andExpect(view().name("redirect:/dinosaurs/" + TEST_DINOSAUR_ID));
	}

	@Test
	void testProcessFindFormNoDinosaursFound() throws Exception {
		Page<Dinosaur> tasks = new PageImpl<>(List.of());
		when(this.dinosaurs.findByNameStartingWith(eq("Unknown Dinosaur"), any(Pageable.class))).thenReturn(tasks);
		mockMvc.perform(get("/dinosaurs?page=1").param("name", "Unknown Dinosaur"))
			.andExpect(status().isOk())
			.andExpect(model().attributeHasFieldErrors("dinosaur", "name"))
			.andExpect(model().attributeHasFieldErrorCode("dinosaur", "name", "notFound"))
			.andExpect(view().name("dinosaurs/findDinosaurs"));
	}

	@Test
	void testInitUpdateDinosaurForm() throws Exception {
		mockMvc.perform(get("/dinosaurs/{dinosaurId}/edit", TEST_DINOSAUR_ID))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("dinosaur"))
			.andExpect(model().attribute("dinosaur", hasProperty("name", is("T-Rex"))))
			.andExpect(model().attribute("dinosaur", hasProperty("species", is("Theropoda"))))
			.andExpect(model().attribute("dinosaur", hasProperty("sex", is("Male"))))
			.andExpect(model().attribute("dinosaur", hasProperty("countryOfOrigin", is("USA"))))
			.andExpect(model().attribute("dinosaur", hasProperty("numberOfScales", is(2000))))
			.andExpect(view().name("dinosaurs/createOrUpdateDinosaurForm"));
	}

	@Test
	void testProcessUpdateDinosaurFormSuccess() throws Exception {
		mockMvc
			.perform(post("/dinosaurs/{dinosaurId}/edit", TEST_DINOSAUR_ID).param("name", "Velociraptor")
				.param("species", "Dromaeosauridae")
				.param("sex", "Female")
				.param("countryOfOrigin", "Mongolia")
				.param("numberOfScales", "1500"))
			.andExpect(status().is3xxRedirection())
			.andExpect(view().name("redirect:/dinosaurs/{dinosaurId}"));
	}

	@Test
	void testProcessUpdateDinosaurFormUnchangedSuccess() throws Exception {
		mockMvc.perform(post("/dinosaurs/{dinosaurId}/edit", TEST_DINOSAUR_ID))
			.andExpect(status().is3xxRedirection())
			.andExpect(view().name("redirect:/dinosaurs/{dinosaurId}"));
	}

	@Test
	void testProcessUpdateDinosaurFormHasErrors() throws Exception {
		mockMvc
			.perform(post("/dinosaurs/{dinosaurId}/edit", TEST_DINOSAUR_ID).param("name", "Velociraptor")
				.param("species", "Dromaeosauridae")
				.param("sex", "Female")
				.param("countryOfOrigin", "Mongolia")
				.param("numberOfScales", ""))
			.andExpect(status().isOk())
			.andExpect(model().attributeHasErrors("dinosaur"))
			.andExpect(model().attributeHasFieldErrors("dinosaur", "numberOfScales"))
			.andExpect(view().name("dinosaurs/createOrUpdateDinosaurForm"));
	}

	@Test
	void testShowDinosaur() throws Exception {
		mockMvc.perform(get("/dinosaurs/{dinosaurId}", TEST_DINOSAUR_ID))
			.andExpect(status().isOk())
			.andExpect(model().attribute("dinosaur", hasProperty("name", is("T-Rex"))))
			.andExpect(model().attribute("dinosaur", hasProperty("species", is("Theropoda"))))
			.andExpect(model().attribute("dinosaur", hasProperty("sex", is("Male"))))
			.andExpect(model().attribute("dinosaur", hasProperty("countryOfOrigin", is("USA"))))
			.andExpect(model().attribute("dinosaur", hasProperty("numberOfScales", is(2000))))
			.andExpect(view().name("dinosaurs/dinosaurDetails"));
	}

	@Test
	public void testProcessUpdateDinosaurFormWithIdMismatch() throws Exception {
		int pathDinosaurId = 1;

		Dinosaur dinosaur = new Dinosaur();
		dinosaur.setId(2);
		dinosaur.setName("Triceratops");
		dinosaur.setSpecies("Ceratopsia");
		dinosaur.setSex("Female");
		dinosaur.setCountryOfOrigin("Canada");
		dinosaur.setNumberOfScales(1800);

		when(dinosaurs.findById(pathDinosaurId)).thenReturn(Optional.of(dinosaur));

		mockMvc
			.perform(MockMvcRequestBuilders.post("/dinosaurs/{dinosaurId}/edit", pathDinosaurId)
				.flashAttr("dinosaur", dinosaur))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/dinosaurs/" + pathDinosaurId + "/edit"))
			.andExpect(flash().attributeExists("error"));
	}

}
