package org.springframework.samples.petclinic.dinosaur;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.samples.petclinic.model.NamedEntity;

@Entity
public class Dinosaur extends NamedEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "species")
	@NotBlank
	private String species;

	@Column(name = "sex")
	@NotBlank
	private String sex;

	@Column(name = "country_of_origin")
	@NotBlank
	private String countryOfOrigin;

	@Column(name = "number_of_scales")
	@NotNull
	private Integer numberOfScales;

	// Getters and Setters

	/**
	 * Returns the unique identifier of the Dinosaur.
	 * @return the unique ID of the Dinosaur.
	 */
	public Integer getId() {
		return id;
	}

	/**
	 * Sets the unique identifier of the Dinosaur.
	 * @param id the unique ID to set for the Dinosaur.
	 */
	public void setId(Integer id) {
		this.id = id;
	}

	/**
	 * Returns the species of the Dinosaur.
	 * @return the species of the Dinosaur.
	 */
	public String getSpecies() {
		return species;
	}

	/**
	 * Sets the species of the Dinosaur.
	 * @param species the species to set for the Dinosaur.
	 */
	public void setSpecies(String species) {
		this.species = species;
	}

	/**
	 * Returns the sex of the Dinosaur.
	 * @return the sex of the Dinosaur.
	 */
	public String getSex() {
		return sex;
	}

	/**
	 * Sets the sex of the Dinosaur.
	 * @param sex the sex to set for the Dinosaur.
	 */
	public void setSex(String sex) {
		this.sex = sex;
	}

	/**
	 * Returns the country of origin of the Dinosaur.
	 * @return the country of origin of the Dinosaur.
	 */
	public String getCountryOfOrigin() {
		return countryOfOrigin;
	}

	/**
	 * Sets the country of origin of the Dinosaur.
	 * @param countryOfOrigin the country of origin to set for the Dinosaur.
	 */
	public void setCountryOfOrigin(String countryOfOrigin) {
		this.countryOfOrigin = countryOfOrigin;
	}

	/**
	 * Returns the number of scales of the Dinosaur.
	 * @return the number of scales of the Dinosaur.
	 */
	public Integer getNumberOfScales() {
		return numberOfScales;
	}

	/**
	 * Sets the number of scales of the Dinosaur.
	 * @param numberOfScales the number of scales to set for the Dinosaur.
	 */
	public void setNumberOfScales(Integer numberOfScales) {
		this.numberOfScales = numberOfScales;
	}

}
